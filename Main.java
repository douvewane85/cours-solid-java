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
    public String getTelephone() { return telephone; }
}

interface IPortefeuille {
    float getSolde();
    void ajouter(float montant);
}

interface IWeb3Compatible {
    void transfererSurBlockchain(String adresse, float montant) throws Exception;
}

class PortefeuilleFiat implements IPortefeuille {
    private float solde = 0;
    public float getSolde() { return solde; }
    public void ajouter(float montant) { this.solde += montant; }
    
    public void retirerAuxDistributeurs(float montant) throws Exception {
        if (montant > this.solde) throw new Exception("Solde insuffisant");
        this.solde -= montant;
    }
}

class PortefeuilleCrypto implements IPortefeuille, IWeb3Compatible {
    private float solde = 0;
    public float getSolde() { return solde; }
    public void ajouter(float montant) { this.solde += montant; }
    
    public void transfererSurBlockchain(String adresse, float montant) throws Exception {
        if (montant > this.solde) throw new Exception("Solde insuffisant");
        this.solde -= montant;
    }
}

interface IMethodePaiement {
    float calculerFrais(float montant);
}

class PaiementCarte implements IMethodePaiement {
    public float calculerFrais(float montant) { return montant * 0.015f; }
}

class PaiementVirement implements IMethodePaiement {
    public float calculerFrais(float montant) { return 0f; }
}

class PaiementCrypto implements IMethodePaiement {
    public float calculerFrais(float montant) { return montant * 0.02f; }
}

interface INotifier {
    void envoyer(Utilisateur user, String message);
}

class EmailNotifier implements INotifier {
    public void envoyer(Utilisateur user, String message) {
        // Envoi réel d'email
    }
}

class SmsNotifier implements INotifier {
    public void envoyer(Utilisateur user, String message) {
        // Envoi réel de SMS
    }
}

class HistoriqueRepository {
    private List<String> transactions = new ArrayList<>();
    public void sauvegarder(Utilisateur user, float montant) {
        transactions.add("Action par " + user.getEmail() + " : " + montant);
    }
}

class ServiceNotification {
    private INotifier notifier;
    public ServiceNotification(INotifier notifier) {
        this.notifier = notifier;
    }
    public void notifierUtilisateur(Utilisateur user, String msg) {
        this.notifier.envoyer(user, msg);
    }
}

class GestionnaireTransaction {
    private ServiceNotification notifService;
    private HistoriqueRepository repo;

    public GestionnaireTransaction(ServiceNotification notifService, HistoriqueRepository repo) {
        this.notifService = notifService;
        this.repo = repo;
    }

    public void effectuerDepot(IPortefeuille portefeuille, float montant, Utilisateur user, IMethodePaiement methode) {
        float frais = methode.calculerFrais(montant); 
        portefeuille.ajouter(montant - frais);
        this.repo.sauvegarder(user, montant);
        this.notifService.notifierUtilisateur(user, "Dépôt validé !");
    }
}

public class Main {
    public static void main(String[] args) {
        Utilisateur user = new Utilisateur("Alice", "alice@email.com", "0600000000");
        PortefeuilleFiat walletFiat = new PortefeuilleFiat();
        PortefeuilleCrypto walletCrypto = new PortefeuilleCrypto();
        HistoriqueRepository repo = new HistoriqueRepository();
        
        INotifier emailNotifier = new EmailNotifier();
        ServiceNotification notifService = new ServiceNotification(emailNotifier);
        GestionnaireTransaction gestionnaire = new GestionnaireTransaction(notifService, repo);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running) {
            System.out.println("\n=== MENU WALLET (DIP - ARCHITECTURE FINALE) ===");
            System.out.println("1. Dépôt Virement sur Wallet Fiat (0% frais)");
            System.out.println("2. Dépôt Crypto sur Wallet Crypto (2% frais)");
            System.out.println("3. Quitter");
            System.out.print("Choix : ");
            
            int choix = scanner.nextInt();
            if (choix == 3) {
                running = false;
                System.out.println("Au revoir !");
                break;
            }
            
            System.out.print("Montant : ");
            float montant = scanner.nextFloat();
            
            try {
                if (choix == 1) {
                    gestionnaire.effectuerDepot(walletFiat, montant, user, new PaiementVirement());
                    System.out.println("=> Opération Fiat réussie. Solde: " + walletFiat.getSolde() + " €");
                } else if (choix == 2) {
                    gestionnaire.effectuerDepot(walletCrypto, montant, user, new PaiementCrypto());
                    System.out.println("=> Opération Crypto réussie. Solde: " + walletCrypto.getSolde() + " BTC");
                }
            } catch (Exception e) {
                System.out.println("Erreur: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
