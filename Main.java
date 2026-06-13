import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Utilisateur {
    private String nom;
    private String email;
    private String telephone;
    
    public Utilisateur(String nom, String email, String telephone) {
        this.nom = nom; this.email = email; this.telephone = telephone;
    }
    public String getEmail() { return email; }
}

class Portefeuille {
    private float solde = 0;
    public float getSolde() { return solde; }
    public void ajouter(float montant) { this.solde += montant; }
    public void retirer(float montant) throws Exception {
        if (montant > this.solde) throw new Exception("Solde insuffisant");
        this.solde -= montant;
    }
}

class HistoriqueRepository {
    private List<String> transactions = new ArrayList<>();
    public void sauvegarder(Utilisateur user, float montant) {
        transactions.add("Action par " + user.getEmail() + " : " + montant);
    }
}

class ServiceNotification {
    public void envoyerSms(Utilisateur user, String msg) { /* Envoi SMS */ }
}

class GestionnaireTransaction {
    private ServiceNotification notifService;
    private HistoriqueRepository repo;

    public GestionnaireTransaction(ServiceNotification notifService, HistoriqueRepository repo) {
        this.notifService = notifService;
        this.repo = repo;
    }

    public void effectuerDepot(Portefeuille portefeuille, float montant, Utilisateur user, String methode) {
        float frais = calculerFrais(montant, methode);
        portefeuille.ajouter(montant - frais);
        this.repo.sauvegarder(user, montant);
        this.notifService.envoyerSms(user, "Dépôt validé");
    }

    private float calculerFrais(float montant, String methode) {
        if (methode.equals("CARTE")) return montant * 0.015f;
        if (methode.equals("CRYPTO")) return montant * 0.02f;
        return 0f;
    }
}

public class Main {
    public static void main(String[] args) {
        Utilisateur user = new Utilisateur("Alice", "alice@email.com", "0600000000");
        Portefeuille portefeuille = new Portefeuille();
        HistoriqueRepository repo = new HistoriqueRepository();
        ServiceNotification notifService = new ServiceNotification();
        GestionnaireTransaction gestionnaire = new GestionnaireTransaction(notifService, repo);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running) {
            System.out.println("\n=== MENU WALLET (SRP) ===");
            System.out.println("Solde: " + portefeuille.getSolde() + " €");
            System.out.println("1. Déposer");
            System.out.println("2. Quitter");
            System.out.print("Choix : ");
            
            int choix = scanner.nextInt();
            if (choix == 2) {
                running = false;
                System.out.println("Au revoir !");
                break;
            }
            
            if (choix == 1) {
                System.out.print("Montant du dépôt : ");
                float montant = scanner.nextFloat();
                gestionnaire.effectuerDepot(portefeuille, montant, user, "CARTE");
                System.out.println("=> Dépôt réussi !");
            }
        }
        scanner.close();
    }
}
