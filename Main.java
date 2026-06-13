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

    public void effectuerDepot(IPortefeuille portefeuille, float montant, Utilisateur user, IMethodePaiement methode) {
        float frais = methode.calculerFrais(montant); 
        portefeuille.ajouter(montant - frais);
        this.repo.sauvegarder(user, montant);
        this.notifService.envoyerSms(user, "Dépôt validé");
    }
}

public class Main {
    public static void main(String[] args) {
        Utilisateur user = new Utilisateur("Alice", "alice@email.com", "0600000000");
        PortefeuilleFiat walletFiat = new PortefeuilleFiat();
        PortefeuilleCrypto walletCrypto = new PortefeuilleCrypto();
        HistoriqueRepository repo = new HistoriqueRepository();
        ServiceNotification notifService = new ServiceNotification();
        GestionnaireTransaction gestionnaire = new GestionnaireTransaction(notifService, repo);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running) {
            System.out.println("\n=== MENU WALLET (ISP) ===");
            System.out.println("1. Déposer sur Wallet Fiat (Carte)");
            System.out.println("2. Déposer sur Wallet Crypto (Crypto)");
            System.out.println("3. Quitter");
            System.out.print("Choix : ");
            
            int choix = scanner.nextInt();
            if (choix == 3) {
                running = false;
                System.out.println("Au revoir !");
                break;
            }
            
            try {
                if (choix == 1) {
                    gestionnaire.effectuerDepot(walletFiat, 100f, user, new PaiementCarte());
                    walletFiat.retirerAuxDistributeurs(50f);
                    System.out.println("=> Opérations Fiat réussies. Solde: " + walletFiat.getSolde() + " €");
                } else if (choix == 2) {
                    gestionnaire.effectuerDepot(walletCrypto, 100f, user, new PaiementCrypto());
                    walletCrypto.transfererSurBlockchain("0xABC123...", 30f);
                    System.out.println("=> Opérations Crypto réussies. Solde: " + walletCrypto.getSolde() + " BTC");
                }
            } catch (Exception e) {
                System.out.println("Erreur: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
