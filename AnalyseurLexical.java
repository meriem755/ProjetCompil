package projetcompil;

import java.util.Scanner;

public class AnalyseurLexical {

    // Matrice corrigée : 0=L, 1=D, 2==, 3=<, 4=>, 5=!, 6=+, 7=-, 8=*, 9=/, 10=;, 11=(, 12=), 13={, 14=}, 15=Esp, 16=Autre, 17=", 18=.
    static int[][] matrice = {
        //    L  D  =  <  >  !  +  -  *  /  ;  (  )  {  } Esp Aut "  .
        /*0*/ {1, 2, 3, 5, 5, 5, 7, 7, 7, 8, 9,10,11,12,13, 0,-1,17,18},
        /*1*/ {1, 1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,18}, // Identifiant (peut contenir point pour System.out)
        /*2*/ {-1,2,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // Nombre
        /*3*/ {-1,-1,4,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // = ou ==
        /*4*/ {-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // ==
        /*5*/ {-1,-1,6,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // <, >, ! ou <=, >=, !=
        /*6*/ {-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // <=, >=, !=
        /*7*/ {-1,-1,-1,-1,-1,-1,14,14,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // +, - ou ++, --
        /*8*/ {-1,-1,-1,-1,-1,-1,-1,-1,-1,15,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // / ou commentaire //
        /*9*/ {-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // ;
        /*10*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // (
        /*11*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // )
        /*12*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // {
        /*13*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // }
        /*14*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // ++ ou --
        /*15*/{15,15,15,15,15,15,15,15,15,16,15,15,15,15,15,15,15,15,15}, // Commentaire (tout sauf nouvelle ligne)
        /*16*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // Fin commentaire
        /*17*/{17,17,17,17,17,17,17,17,17,17,17,17,17,17,17,17,17,20,17}, // Chaîne (accepte tout sauf " pour fermer)
        /*18*/{1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // Point (suivi de lettre = System.out)
        /*19*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}, // ERREUR
        /*20*/{-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}  // Chaîne fermée
    };

    static boolean[] estFinal = {
        // 0     1     2     3     4     5     6     7     8     9    10    11    12    13    14    15    16    17    18    19    20
        false, true, true, true, true, true, true, true, false, true, true, true, true, true, true, false, true, false, true, false, true
    };

    static final String NOM = "Bounecer";
    static final String PRENOM = "Meriem";

    static int getCol(char c) {
        if (Character.isLetter(c) || c == '_') return 0;
        if (Character.isDigit(c)) return 1;
        if (c == '=') return 2;
        if (c == '<') return 3;
        if (c == '>') return 4;
        if (c == '!') return 5;
        if (c == '+') return 6;
        if (c == '-') return 7;
        if (c == '*') return 8;
        if (c == '/') return 9;
        if (c == ';') return 10;
        if (c == '(') return 11;
        if (c == ')') return 12;
        if (c == '{') return 13;
        if (c == '}') return 14;
        if (Character.isWhitespace(c)) return 15;
        if (c == '"') return 17;
        if (c == '.') return 18;
        return 16; // Autre (erreur)
    }

    static String getTypeLibelle(int etat, String lexeme) {
        if (etat == 1) {
            if (lexeme.equals("public") || lexeme.equals("class") || lexeme.equals("int") || 
                lexeme.equals("for") || lexeme.equals("if") || lexeme.equals("else") || 
                lexeme.equals("while") || lexeme.equals("return") || lexeme.equals("void") ||
                lexeme.equals("static") || lexeme.equals("String") || lexeme.equals("boolean")) {
                return " (mot-clé)";
            } else if (lexeme.equals(NOM) || lexeme.equals(PRENOM)) {
                return " (Nom/Prénom personnalisé)";
            } else {
                return " (identifiant)";
            }
        } else if (etat == 2) {
            return " (nombre)";
        } else if (etat == 18) {
            return " (point)";
        } else if (etat == 20) {
            return " (chaîne)";
        } else if (etat == 14) {
            return " (incrément/décrément)";
        } else if (etat == 16) {
            return " (commentaire)";
        } else {
            return ""; // symboles
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Entrez un programme:");
        String input = sc.nextLine() + "#";

        int etat = 0;
        StringBuilder lexeme = new StringBuilder();
        int ligne = 1;
        int colonne = 1;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            // Fin du programme
            if (c == '#') {
                if (lexeme.length() > 0) {
                    if (estFinal[etat]) {
                        String token = lexeme.toString();
                        System.out.print("Token reconnu : " + token);
                        System.out.println(getTypeLibelle(etat, token));
                    } else {
                        System.out.println("❌ Erreur lexicale à L" + ligne + ":C" + colonne + 
                                         " : lexème incomplet → \"" + lexeme + "\"");
                    }
                }
                break;
            }

            int col = getCol(c);

            // Gestion des nouvelles lignes pour le suivi
            if (c == '\n') {
                ligne++;
                colonne = 1;
                
                // Si on est dans un commentaire, on le termine
                if (etat == 15) {
                    etat = 16; // Fin du commentaire
                    if (lexeme.length() > 0 && estFinal[etat]) {
                        // On ignore les commentaires (ne pas afficher)
                        lexeme.setLength(0);
                        etat = 0;
                    }
                }
                continue;
            } else {
                colonne++;
            }

            // Caractère invalide
            if (col == 16) {
                if (lexeme.length() > 0 && estFinal[etat]) {
                    String token = lexeme.toString();
                    System.out.print("Token reconnu : " + token);
                    System.out.println(getTypeLibelle(etat, token));
                }
                System.out.println("❌ Erreur lexicale à L" + ligne + ":C" + colonne + 
                                 " : caractère invalide → '" + c + "'");
                lexeme.setLength(0);
                etat = 0;
                continue;
            }

            // Vérification des limites de la matrice
            if (etat >= matrice.length || col >= matrice[etat].length) {
                System.out.println("❌ Erreur interne : état=" + etat + " col=" + col);
                lexeme.setLength(0);
                etat = 0;
                continue;
            }

            int nouvelEtat = matrice[etat][col];

            // Transition impossible
            if (nouvelEtat == -1) {
                // CORRECTION MAJEURE : Vérifier si l'état actuel est final AVANT de signaler l'erreur
                if (lexeme.length() > 0 && estFinal[etat]) {
                    String token = lexeme.toString();
                    System.out.print("Token reconnu : " + token);
                    System.out.println(getTypeLibelle(etat, token));
                    lexeme.setLength(0);
                    etat = 0;
                    
                    // Retraiter ce caractère depuis l'état initial
                    i--;
                    continue;
                } else {
                    if (lexeme.length() > 0) {
                        System.out.println("❌ Erreur lexicale à L" + ligne + ":C" + colonne + 
                                         " : suite non reconnue → \"" + lexeme + c + "\"");
                    } else {
                        System.out.println("❌ Erreur lexicale à L" + ligne + ":C" + colonne + 
                                         " : caractère inattendu → '" + c + "'");
                    }
                    lexeme.setLength(0);
                    etat = 0;
                    continue;
                }
            }

            // Ne pas inclure les espaces dans le lexème
            if (col != 15) {
                lexeme.append(c);
            } else {
                // Espace rencontré : si état final, terminer le token
                if (lexeme.length() > 0 && estFinal[etat]) {
                    String token = lexeme.toString();
                    System.out.print("Token reconnu : " + token);
                    System.out.println(getTypeLibelle(etat, token));
                    lexeme.setLength(0);
                    etat = 0;
                }
            }

            etat = nouvelEtat;

            // Si état final atteint ET que le prochain caractère ne peut pas continuer
            // on vérifie ici pour les symboles simples
            if (estFinal[etat] && etat >= 9 && etat <= 14 && etat != 14) {
                // Symboles simples : ; ( ) { } qui sont toujours finaux immédiatement
                String token = lexeme.toString();
                System.out.print("Token reconnu : " + token);
                System.out.println(getTypeLibelle(etat, token));
                lexeme.setLength(0);
                etat = 0;
            }
        }

        System.out.println("\n✅ Analyse lexicale terminée.");
    }
}