package ecrans; // la classe appartient au package « ecrans »

// Point de départ du programme. Cette classe n'hérite pas de Application :
// lancer directement une classe qui en hérite (depuis VS Code ou un .jar) provoque
// l'erreur « JavaFX runtime components are missing ». On passe donc par ici.
public class Lanceur {
    public static void main(String[] args) {
        ApplicationToong.main(args); // démarre l'application Toong
    }
}
