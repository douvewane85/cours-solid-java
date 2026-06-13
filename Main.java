import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Utilisateur {
    private String nom;
    private String email;
    private String telephone;
    private float solde = 0;
    
    public Utilisateur(String nom, String email, String telephone) {
        this.nom = nom; this.email = email; this.telephone = telephone;
    }
    public float getSolde() { return solde; }
    public void setSolde(float solde) { this.solde = solde; }
    public String getEmail() { return email; }
}

class GestionWallet {
    private List<String> transactions = new ArrayList<>(); // Stockage des données en mémoire

    public void effectuerDepot(Utilisateur user, float montant, String methode) {
        float frais = calculerFrais(montant, methode);
        ajouterFonds(user, montant - frais);
        sauvegarderEnBaseDeDonnees(user, "Dépôt", montant);
        envoyerSmsConfirmation(user, "Dépôt de " + montant + " validé.");
    }

    public void effectuerRetrait(Utilisateur user, float montant) throws Exception {
        retirerFonds(user, montant);
        sauvegarderEnBaseDeDonnees(user, "Retrait", montant);
        envoyerSmsConfirmation(user, "Retrait de " + montant + " validé.");
    }

    private float calculerFrais(float montant, String methode) {
        // Violation OCP : Modification nécessaire à chaque nouveau moyen de paiement
        if (methode.equals("CARTE")) return montant * 0.015f;
        if (methode.equals("CRYPTO")) return montant * 0.02f;
        return 0f;
    }

    private void ajouterFonds(Utilisateur user, float montant) {
        // Violation SRP
        user.setSolde(user.getSolde() + montant);
    }

    private void retirerFonds(Utilisateur user, float montant) throws Exception {
        if (montant > user.getSolde()) throw new Exception("Solde insuffisant");
        user.setSolde(user.getSolde() - montant);
    }

    private void sauvegarderEnBaseDeDonnees(Utilisateur user, String type, float montant) {
        // Violation SRP & DIP : La classe gère elle-même son stockage
        transactions.add("User: " + user.getEmail() + " | Type: " + type + " | Montant: " + montant);
    }

    private void envoyerSmsConfirmation(Utilisateur user, String message) {
        // Violation SRP & DIP
        // System.out.println("Envoi SMS via Twilio API...");
    }
}

public class Main {
    public static void main(String[] args) {
        Utilisateur user = new Utilisateur("Alice", "alice@email.com", "0600000000");
        GestionWallet gestionWallet = new GestionWallet();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running) {
            System.out.println("\n=== MENU WALLET (MONOLITHE) ===");
            System.out.println("Solde: " + user.getSolde() + " €");
            System.out.println("1. Déposer via Carte");
            System.out.println("2. Retirer");
            System.out.println("3. Quitter");
            System.out.print("Choix : ");
            
            int choix = scanner.nextInt();
            if (choix == 3) {
                running = false;
                System.out.println("Au revoir !");
                break;
            }
            
            if (choix == 1) {
                System.out.print("Montant du dépôt : ");
                float montant = scanner.nextFloat();
                gestionWallet.effectuerDepot(user, montant, "CARTE");
                System.out.println("=> Dépôt réussi !");
            } else if (choix == 2) {
                System.out.print("Montant du retrait : ");
                float montant = scanner.nextFloat();
                try {
                    gestionWallet.effectuerRetrait(user, montant);
                    System.out.println("=> Retrait réussi !");
                } catch (Exception e) {
                    System.out.println("=> Erreur : " + e.getMessage());
                }
            }
        }
        scanner.close();
    }
}
