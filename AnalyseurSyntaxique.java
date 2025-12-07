package projetcompil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Token {
    String lexeme;
    String type;
    int ligne;
    int colonne;

    Token(String lexeme, String type) {
        this(lexeme, type, 1, 1);
    }
    
    Token(String lexeme, String type, int ligne, int colonne) {
        this.lexeme = lexeme;
        this.type = type;
        this.ligne = ligne;
        this.colonne = colonne;
    }

    @Override
    public String toString() {
        return lexeme + " (" + type + ")";
    }
}

public class AnalyseurSyntaxique {

    static List<Token> tokens = new ArrayList<>();
    static int position = 0;
    static boolean erreur = false;

    // Lexer CORRIGÉ : gère correctement ++, --, ==, <=, >=, != ET ligne/colonne
    static void lexer(String code) {
        int i = 0;
        int ligne = 1;
        int colonne = 1;
        
        while (i < code.length()) {
            char c = code.charAt(i);
            int ligneDeb = ligne;
            int colonneDeb = colonne;

            // Ignorer les espaces
            if (Character.isWhitespace(c)) {
                if (c == '\n') {
                    ligne++;
                    colonne = 1;
                } else {
                    colonne++;
                }
                i++;
                continue;
            }

            // Mots-clés et identifiants
            if (Character.isLetter(c) || c == '_') {
                StringBuilder sb = new StringBuilder();
                while (i < code.length() && (Character.isLetterOrDigit(code.charAt(i)) || code.charAt(i) == '_')) {
                    sb.append(code.charAt(i));
                    i++;
                    colonne++;
                }
                String mot = sb.toString();
                if (mot.equals("public") || mot.equals("class") || mot.equals("static") || 
                    mot.equals("int") || mot.equals("for") || mot.equals("if") || 
                    mot.equals("else") || mot.equals("return") || mot.equals("void") || 
                    mot.equals("String") || mot.equals("while") || mot.equals("boolean")) {
                    tokens.add(new Token(mot, "MOT_CLE", ligneDeb, colonneDeb));
                } else {
                    tokens.add(new Token(mot, "ID", ligneDeb, colonneDeb));
                }
                continue;
            }

            // Nombres
            if (Character.isDigit(c)) {
                StringBuilder sb = new StringBuilder();
                while (i < code.length() && Character.isDigit(code.charAt(i))) {
                    sb.append(code.charAt(i));
                    i++;
                    colonne++;
                }
                tokens.add(new Token(sb.toString(), "NOMBRE", ligneDeb, colonneDeb));
                continue;
            }

            // Opérateurs composés
            if (i + 1 < code.length()) {
                String doubleChar = "" + c + code.charAt(i + 1);
                if (doubleChar.equals("++") || doubleChar.equals("--")) {
                    tokens.add(new Token(doubleChar, "INCREMENT", ligneDeb, colonneDeb));
                    i += 2;
                    colonne += 2;
                    continue;
                }
                if (doubleChar.equals("==") || doubleChar.equals("<=") || 
                    doubleChar.equals(">=") || doubleChar.equals("!=")) {
                    tokens.add(new Token(doubleChar, "COMPARAISON", ligneDeb, colonneDeb));
                    i += 2;
                    colonne += 2;
                    continue;
                }
            }

            // Opérateurs simples
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                tokens.add(new Token("" + c, "OPERATEUR", ligneDeb, colonneDeb));
                i++;
                colonne++;
                continue;
            }

            if (c == '<' || c == '>' || c == '!') {
                tokens.add(new Token("" + c, "COMPARAISON", ligneDeb, colonneDeb));
                i++;
                colonne++;
                continue;
            }

            if (c == '=') {
                tokens.add(new Token("" + c, "AFFECTATION", ligneDeb, colonneDeb));
                i++;
                colonne++;
                continue;
            }

            // Symboles
            if (c == ';' || c == '(' || c == ')' || c == '{' || c == '}' || 
                c == ',' || c == '.' || c == '[' || c == ']') {
                tokens.add(new Token("" + c, "SYMBOLE", ligneDeb, colonneDeb));
                i++;
                colonne++;
                continue;
            }

            // Chaînes de caractères
            if (c == '"') {
                StringBuilder sb = new StringBuilder();
                sb.append(c);
                i++;
                colonne++;
                while (i < code.length() && code.charAt(i) != '"') {
                    if (code.charAt(i) == '\n') {
                        ligne++;
                        colonne = 1;
                    } else {
                        colonne++;
                    }
                    sb.append(code.charAt(i));
                    i++;
                }
                if (i < code.length()) {
                    sb.append(code.charAt(i));
                    i++;
                    colonne++;
                }
                tokens.add(new Token(sb.toString(), "CHAINE", ligneDeb, colonneDeb));
                continue;
            }

            // Caractère inconnu
            tokens.add(new Token("" + c, "INCONNU", ligneDeb, colonneDeb));
            i++;
            colonne++;
        }
        tokens.add(new Token("#", "EOF", ligne, colonne));
    }

    static Token courant() {
        if (position < tokens.size()) return tokens.get(position);
        return new Token("EOF", "EOF");
    }

    static void prochain() {
        position++;
    }

    static boolean verifier(String type) {
        return courant().type.equals(type);
    }

    static boolean verifierValeur(String valeur) {
        return courant().lexeme.equals(valeur);
    }

    static void consommer(String type, String message) {
        if (verifier(type)) {
            System.out.println("  ✓ " + courant());
            prochain();
        } else {
            Token t = courant();
            System.out.println("  ❌ Erreur L" + t.ligne + ":C" + t.colonne + " : " + message + " (trouvé: " + t.lexeme + ")");
            erreur = true;
            // MODE RÉCUPÉRATION : continuer l'analyse malgré l'erreur
            prochain(); // Sauter le token problématique
        }
    }

    static void consommerValeur(String valeur, String message) {
        if (verifierValeur(valeur)) {
            System.out.println("  ✓ " + courant());
            prochain();
        } else {
            Token t = courant();
            System.out.println("  ❌ Erreur L" + t.ligne + ":C" + t.colonne + " : " + message + " (trouvé: " + t.lexeme + ")");
            erreur = true;
            // MODE RÉCUPÉRATION : continuer l'analyse
            prochain(); // Sauter le token problématique
        }
    }

    // GRAMMAIRE FORMELLE POUR JAVA AVEC BOUCLE FOR

    // Z → Programme #
    static void Z() {
        System.out.println("\n=== ANALYSE SYNTAXIQUE ===\n");
        Programme();
        if (verifierValeur("#") && !erreur) {
            System.out.println("\n✅ PROGRAMME ACCEPTÉ");
        } else {
            System.out.println("\n❌ PROGRAMME REFUSÉ");
        }
    }

    // Programme → Classe
    static void Programme() {
        System.out.println("→ Programme");
        Classe();
    }

    // Classe → Modif class ID { CorpsClasse } | Methode (accepte méthode seule)
    static void Classe() {
        System.out.println("→ Classe");
        
        // Vérifier si c'est une classe complète ou juste une méthode
        if (verifierValeur("public")) {
            int posAvant = position;
            prochain();
            
            // Si c'est "public class" → classe complète
            if (verifierValeur("class")) {
                prochain();
                consommer("ID", "Nom de classe attendu");
                consommerValeur("{", "'{' attendu");
                CorpsClasse();
                consommerValeur("}", "'}' attendu");
            } 
            // Si c'est "public static" → méthode seule
            else {
                position = posAvant; // Revenir en arrière
                Methode();
            }
        } else {
            System.out.println("  ❌ Erreur : 'public' attendu");
            erreur = true;
        }
    }

    // CorpsClasse → Membre CorpsClasse | ε
    static void CorpsClasse() {
        System.out.println("→ CorpsClasse");
        
        // CORRECTION : Ne plus vérifier !erreur
        while (!verifierValeur("}") && !verifier("EOF")) {
            if (verifierValeur("public") || verifierValeur("private") || 
                verifierValeur("static") || verifierValeur("void") || 
                verifierValeur("int") || verifierValeur("String")) {
                Methode();
            } else {
                System.out.println("  ❌ Erreur : membre de classe attendu");
                erreur = true;
                prochain(); // MODE RÉCUPÉRATION
            }
        }
    }

    // Methode → Modif Type ID ( Params ) Bloc
    static void Methode() {
        System.out.println("→ Méthode");
        
        // Modificateurs
        while (verifierValeur("public") || verifierValeur("private") || verifierValeur("static")) {
            prochain();
        }
        
        // Type de retour
        if (verifierValeur("void") || verifierValeur("int") || verifierValeur("String") || verifierValeur("boolean")) {
            prochain();
        } else {
            System.out.println("  ❌ Erreur : type de retour attendu");
            erreur = true;
        }
        
        consommer("ID", "Nom de méthode attendu");
        consommerValeur("(", "'(' attendu");
        
        Parametres();
        
        consommerValeur(")", "')' attendu");
        
        Bloc();
    }

    // Parametres → Type ID AutresParams | ε
    static void Parametres() {
        if (verifierValeur("int") || verifierValeur("String") || verifierValeur("boolean")) {
            prochain(); // type
            
            // Support de String[] args
            if (verifierValeur("[")) {
                prochain();
                if (verifierValeur("]")) {
                    prochain();
                } else {
                    System.out.println("  ❌ Erreur : ']' attendu");
                    erreur = true;
                }
            }
            
            consommer("ID", "Nom de paramètre attendu");
            
            // Autres paramètres
            while (verifierValeur(",")) {
                prochain();
                if (verifierValeur("int") || verifierValeur("String") || verifierValeur("boolean")) {
                    prochain();
                    
                    // Support de Type[] param
                    if (verifierValeur("[")) {
                        prochain();
                        if (verifierValeur("]")) {
                            prochain();
                        }
                    }
                    
                    consommer("ID", "Nom de paramètre attendu");
                }
            }
        }
    }

    // Bloc → { Instructions } | Instruction
    static void Bloc() {
        System.out.println("→ Bloc");
        
        if (verifierValeur("{")) {
            consommerValeur("{", "'{' attendu");
            Instructions();
            consommerValeur("}", "'}' attendu");
        } else {
            // Instruction unique sans accolades
            InstructionUnique();
        }
    }
    
    // InstructionUnique → une seule instruction
    static void InstructionUnique() {
        if (verifierValeur("int") || verifierValeur("String") || verifierValeur("boolean")) {
            Declaration();
        } else if (verifierValeur("for")) {
            InstructionFor();
        } else if (verifierValeur("if")) {
            InstructionIf();
        } else if (verifierValeur("while")) {
            InstructionWhile();
        } else if (verifierValeur("return")) {
            InstructionReturn();
        } else if (verifier("ID")) {
            // Vérifier si c'est un appel de méthode ou une affectation
            int posAvant = position;
            prochain();
            
            if (verifierValeur(".") || verifierValeur("(")) {
                position = posAvant;
                InstructionExpression();
            } else {
                position = posAvant;
                Affectation();
            }
        } else {
            System.out.println("  ❌ Erreur : instruction attendue");
            erreur = true;
            prochain();
        }
    }

    // Instructions → Instruction Instructions | ε
    static void Instructions() {
        System.out.println("→ Instructions");
        
        // CORRECTION : Ne plus vérifier !erreur, continuer malgré les erreurs
        while (!verifierValeur("}") && !verifier("EOF")) {
            if (verifierValeur("int") || verifierValeur("String") || verifierValeur("boolean")) {
                Declaration();
            } else if (verifierValeur("for")) {
                InstructionFor();
            } else if (verifierValeur("if")) {
                InstructionIf();
            } else if (verifierValeur("while")) {
                InstructionWhile();
            } else if (verifierValeur("return")) {
                InstructionReturn();
            } else if (verifier("ID")) {
                // Vérifier si c'est un appel de méthode ou une affectation
                int posAvant = position;
                prochain(); // consomme l'ID
                
                if (verifierValeur(".")) {
                    // C'est un appel de méthode qualifié (System.out.println)
                    position = posAvant; // revenir en arrière
                    InstructionExpression();
                } else if (verifier("AFFECTATION") || verifier("INCREMENT")) {
                    // C'est une affectation
                    position = posAvant; // revenir en arrière
                    Affectation();
                } else if (verifierValeur("(")) {
                    // C'est un appel de méthode simple (println(...))
                    position = posAvant; // revenir en arrière
                    InstructionExpression();
                } else {
                    position = posAvant; // revenir en arrière
                    Affectation();
                }
            } else {
                break;
            }
        }
    }

    // Declaration → Type ID InitOpt ;
    static void Declaration() {
        System.out.println("→ Déclaration");
        
        prochain(); // type
        consommer("ID", "Nom de variable attendu");
        
        if (verifier("AFFECTATION")) {
            prochain();
            Expression();
        }
        
        consommerValeur(";", "';' attendu");
    }

    // Affectation → ID = Expression ; | ID ++ ;
    static void Affectation() {
        System.out.println("→ Affectation");
        
        consommer("ID", "Identifiant attendu");
        
        if (verifier("INCREMENT")) {
            prochain();
        } else if (verifier("AFFECTATION")) {
            prochain();
            Expression();
        } else {
            System.out.println("  ❌ Erreur : '=' ou '++' attendu");
            erreur = true;
        }
        
        consommerValeur(";", "';' attendu");
    }

    // InstructionFor → for ( InitFor ; Condition ; IncrementFor ) Bloc
    static void InstructionFor() {
        System.out.println("→ Instruction FOR");
        
        consommerValeur("for", "'for' attendu");
        consommerValeur("(", "'(' attendu");
        
        // Initialisation
        InitFor();
        consommerValeur(";", "';' attendu après init");
        
        // Condition
        Condition();
        consommerValeur(";", "';' attendu après condition");
        
        // Incrément
        IncrementFor();
        
        consommerValeur(")", "')' attendu");
        
        Bloc();
    }

    // InitFor → Type ID = Expression | ID = Expression | ε
    static void InitFor() {
        System.out.println("  → InitFor");
        
        if (verifierValeur("int") || verifierValeur("String") || verifierValeur("boolean")) {
            prochain(); // type
            consommer("ID", "Nom de variable attendu");
            consommer("AFFECTATION", "'=' attendu");
            Expression();
        } else if (verifier("ID")) {
            consommer("ID", "Identifiant attendu");
            consommer("AFFECTATION", "'=' attendu");
            Expression();
        }
        // Sinon ε (vide)
    }

    // Condition → Expression Comparateur Expression | ε
    static void Condition() {
        System.out.println("  → Condition");
        
        if (verifier("ID") || verifier("NOMBRE") || verifierValeur("(")) {
            Expression();
            if (verifier("COMPARAISON")) {
                prochain();
                Expression();
            }
        }
    }

    // IncrementFor → ID ++ | ID = Expression | ε
    static void IncrementFor() {
        System.out.println("  → IncrementFor");
        
        if (verifier("ID")) {
            consommer("ID", "Identifiant attendu");
            
            if (verifier("INCREMENT")) {
                prochain();
            } else if (verifier("AFFECTATION")) {
                prochain();
                Expression();
            }
        }
    }

    // InstructionIf → if ( Condition ) Bloc ElseOpt
    static void InstructionIf() {
        System.out.println("→ Instruction IF");
        
        consommerValeur("if", "'if' attendu");
        consommerValeur("(", "'(' attendu");
        Condition();
        consommerValeur(")", "')' attendu");
        Bloc();
        
        if (verifierValeur("else")) {
            prochain();
            Bloc();
        }
    }

    // InstructionWhile → while ( Condition ) Bloc
    static void InstructionWhile() {
        System.out.println("→ Instruction WHILE");
        
        consommerValeur("while", "'while' attendu");
        consommerValeur("(", "'(' attendu");
        Condition();
        consommerValeur(")", "')' attendu");
        Bloc();
    }

    // InstructionReturn → return Expression ;
    static void InstructionReturn() {
        System.out.println("→ Instruction RETURN");
        
        consommerValeur("return", "'return' attendu");
        
        if (!verifierValeur(";")) {
            Expression();
        }
        
        consommerValeur(";", "';' attendu");
    }

    // InstructionExpression → Expression ;
    static void InstructionExpression() {
        System.out.println("→ Instruction Expression (appel de méthode)");
        
        Expression();
        consommerValeur(";", "';' attendu");
    }

    // Expression → Terme SuiteExpression
    static void Expression() {
        System.out.println("  → Expression");
        Terme();
        SuiteExpression();
    }

    // SuiteExpression → Operateur Terme SuiteExpression | ε
    static void SuiteExpression() {
        if (verifier("OPERATEUR")) {
            prochain();
            Terme();
            SuiteExpression();
        }
    }

    // Terme → NOMBRE | ID AppelOpt | ( Expression ) | CHAINE
    static void Terme() {
        System.out.println("  → Terme");
        
        if (verifier("NOMBRE")) {
            prochain();
        } else if (verifier("ID")) {
            prochain();
            // Support des appels de méthode : System.out.println()
            while (verifierValeur(".")) {
                prochain();
                if (verifier("ID")) {
                    consommer("ID", "Identifiant attendu après '.'");
                }
            }
            // Appel de méthode
            if (verifierValeur("(")) {
                prochain();
                ArgumentsAppel();
                consommerValeur(")", "')' attendu");
            }
        } else if (verifierValeur("(")) {
            prochain();
            Expression();
            consommerValeur(")", "')' attendu");
        } else if (verifier("CHAINE")) {
            prochain();
        } else {
            System.out.println("  ❌ Erreur : terme attendu (nombre, id, chaîne ou expression)");
            erreur = true;
        }
    }

    // ArgumentsAppel → Expression AutresArgs | ε
    static void ArgumentsAppel() {
        if (!verifierValeur(")")) {
            Expression();
            while (verifierValeur(",")) {
                prochain();
                Expression();
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("ANALYSEUR SYNTAXIQUE JAVA ");

        System.out.println("\n Entrez votre code Java :\n");
        
        StringBuilder codeBuilder = new StringBuilder();
        String premiereLigne = sc.nextLine();
        codeBuilder.append(premiereLigne).append("\n");
        
        int accoladesOuvrantes = compterChar(premiereLigne, '{');
        int accoladesFermantes = compterChar(premiereLigne, '}');
        
        // Continuer à lire tant que les accolades ne sont pas équilibrées
        // ou si aucune accolade n'a encore été vue
        while (sc.hasNextLine() && (accoladesOuvrantes == 0 || accoladesOuvrantes != accoladesFermantes)) {
            String ligne = sc.nextLine();
            
            // Ignorer les lignes vides à la fin
            if (ligne.trim().isEmpty() && accoladesOuvrantes == accoladesFermantes) {
                break;
            }
            
            codeBuilder.append(ligne).append("\n");
            accoladesOuvrantes += compterChar(ligne, '{');
            accoladesFermantes += compterChar(ligne, '}');
            
            // Si les accolades sont équilibrées et qu'on a au moins une accolade
            if (accoladesOuvrantes > 0 && accoladesOuvrantes == accoladesFermantes) {
                break;
            }
        }
        
        String code = codeBuilder.toString().trim();
        
        if (code.isEmpty()) {
            System.out.println("❌ Erreur : Aucun code entré !");
            return;
        }

        // Analyse lexicale
        lexer(code);

        System.out.println("\n=== TOKENS GÉNÉRÉS ===");
        for (Token t : tokens) {
            System.out.println(t);
        }

        // Analyse syntaxique
        position = 0;
        erreur = false;
        Z();
    }
    
    // Fonction utilitaire pour compter les occurrences d'un caractère
    static int compterChar(String str, char c) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == c) count++;
        }
        return count;
    }
}