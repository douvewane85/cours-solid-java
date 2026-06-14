# Plan de Cours : Les Principes SOLID en Programmation Orientée Objet

## Public Cible
Développeurs, étudiants en informatique (niveau intermédiaire).

## Objectifs du Cours
- Comprendre les enjeux de la conception logicielle (maintenabilité, évolutivité, testabilité).
- Maîtriser chacun des 5 principes SOLID.
- Savoir identifier les "code smells" (mauvaises pratiques) liés au non-respect de ces principes.
- Être capable de refactoriser un code existant pour le rendre conforme à SOLID.

## Présentation du Projet Fil Rouge : Le Système "Wallet"
Tout au long de cette formation, l'apprentissage sera articulé autour d'un projet de développement unique et évolutif : la conception d'un **Système de Gestion de Wallet (Portefeuille Numérique)**.
Ce fil rouge simulera le cycle de vie réel d'une application logicielle. Les apprenants débuteront le cours en codant une version monolithique et fortement couplée du Wallet (gérant pêle-mêle les soldes, les méthodes de paiement, la blockchain et l'envoi de SMS). 
À chaque nouveau module, leur mission sera d'auditer cette base de code et de la refactoriser concrètement en appliquant le principe SOLID tout juste étudié, pour finalement aboutir à une architecture propre, robuste et totalement extensible.

---

## Module 0 : Prérequis et Bases de la POO (1h)
Pour aborder ce cours dans de bonnes conditions, les apprenants doivent rafraîchir ou valider leurs connaissances sur la Programmation Orientée Objet.
*   **Concepts clés :** Classes, Objets, Méthodes, Attributs, Constructeurs.
*   **Mécanismes avancés :** Héritage, Encapsulation, Polymorphisme, Interfaces et Classes Abstraites.

> **💳 EXERCICE D'APPLICATION : PROJET FIL ROUGE - ÉTAPE 0 (Lancement)**
> Les apprenants s'échauffent sur les bases de la POO en créant l'état initial du projet :
> 1. **Encapsulation :** Créer une classe `Utilisateur` avec des propriétés privées (nom, email, solde) et des getters/setters sécurisés.
> 2. **Le Monolithe (Anti-pattern) :** Créer une énorme classe `GestionWallet`. Cette classe doit absolument tout faire : gérer le solde, valider les dépôts/retraits, calculer les frais de transaction, sauvegarder l'historique en base de données, et envoyer un SMS à chaque opération. Cette classe est volontairement mal conçue et très couplée, et servira de point de départ (legacy code) pour les futurs refactoring.

---

## Module 1 : Introduction à la Conception Logicielle (30 min)
*   **Les défis du développement logiciel :** La dette technique, le code spaghetti, la rigidité et la fragilité du code.
*   **Qu'est-ce que SOLID ?** Acronyme introduit par Robert C. Martin (Uncle Bob).
*   **Pourquoi SOLID ?** Réduire les couplages, augmenter la cohésion, faciliter les tests unitaires et le travail en équipe.

---

## Module 2 : [S] Single Responsibility Principle - Principe de Responsabilité Unique (1h)
> *"Une classe ne devrait avoir qu'une seule raison de changer."*

*   **Concept :** Séparation des préoccupations (Separation of Concerns). Chaque classe ou module doit avoir une seule responsabilité métier.
*   **Code Smell :** Les "God Classes" (classes à tout faire).

> **💳 EXERCICE D'APPLICATION : PROJET FIL ROUGE - ÉTAPE S**
> **Objectif : Refactorisation du monolithe.**
> *Contexte :* La classe `GestionWallet` (créée au Module 0) est devenue trop grosse et impossible à maintenir.
> *Consigne :* Découpez cette classe en responsabilités distinctes. Vous devez créer :
> - Une classe `Portefeuille` (qui gère uniquement l'état du solde).
> - Un `GestionnaireTransaction` (qui exécute les opérations mathématiques et valide les plafonds).
> - Un `HistoriqueRepository` (pour la logique de sauvegarde).
> - Un `ServiceNotification` (pour la logique d'envoi de messages).

---

## Module 3 : [O] Open/Closed Principle - Principe Ouvert/Fermé (1h)
> *"Les entités logicielles doivent être ouvertes à l'extension, mais fermées à la modification."*

*   **Concept :** Pouvoir ajouter de nouvelles fonctionnalités sans modifier le code source existant (utilisation du polymorphisme ou du pattern Strategy).
*   **Code Smell :** Des chaînes interminables de `if/else` ou `switch` pour gérer de nouveaux types.

> **💳 EXERCICE D'APPLICATION : PROJET FIL ROUGE - ÉTAPE O**
> **Objectif : Gérer plusieurs méthodes de paiement sans toucher au cœur.**
> *Contexte :* Le Wallet souhaite ajouter plusieurs méthodes de rechargement (Carte Bancaire, Virement, Crypto), chacune ayant un mode de calcul de frais différent.
> *Consigne :* Au lieu d'utiliser des blocs "if/else" dans le `GestionnaireTransaction` pour calculer les frais, créez une interface `IMethodePaiement` (avec une méthode `calculerFrais()`). Chaque méthode de paiement implémentera sa propre logique. Le système doit pouvoir accepter une future méthode (ex: PayPal) sans aucune modification du code existant.

---

## Module 4 : [L] Liskov Substitution Principle - Principe de Substitution de Liskov (1h)
> *"Les objets d'une classe dérivée doivent pouvoir remplacer les objets de la classe de base sans altérer le bon fonctionnement du programme."*

*   **Concept :** Les sous-classes doivent respecter le contrat défini par la classe parente. L'héritage doit être comportemental, pas juste structurel.
*   **Code Smell :** Une méthode héritée qui lance une exception `NotImplementedException` ou l'utilisation intensive de vérifications de type (`instanceof`).

> **💳 EXERCICE D'APPLICATION : PROJET FIL ROUGE - ÉTAPE L**
> **Objectif : Corriger une hiérarchie d'héritage abusive.**
> *Contexte :* Vous décidez d'introduire un `CryptoWallet` qui hérite directement de votre classe de base `Portefeuille`. Or, le `Portefeuille` classique possède une méthode `RetirerAuxDistributeurs(montant)`. Puisqu'on ne peut pas retirer directement de la cryptomonnaie liquide à un distributeur, votre `CryptoWallet` lève une exception non prévue lorsqu'on appelle cette méthode.
> *Consigne :* Identifiez la violation du principe de Liskov. Restructurez la hiérarchie d'héritage (par exemple avec une abstraction de plus haut niveau) pour isoler les portefeuilles "Fiat" (monnaie physique) des portefeuilles virtuels.

---

## Module 5 : [I] Interface Segregation Principle - Principe de Ségrégation des Interfaces (1h)
> *"Aucun client ne devrait être forcé de dépendre de méthodes qu'il n'utilise pas."*

*   **Concept :** Préférer plusieurs petites interfaces spécifiques plutôt qu'une seule grosse interface (Fat Interface).
*   **Code Smell :** L'implémentation de méthodes "vides" (dummy) justes pour satisfaire une interface trop large.

> **💳 EXERCICE D'APPLICATION : PROJET FIL ROUGE - ÉTAPE I**
> **Objectif : Éviter les interfaces "fourre-tout".**
> *Contexte :* Pour uniformiser votre code, vous aviez créé une grosse interface `IPortefeuille` qui contenait `getSolde()`, `effectuerVirement()`, mais aussi `getAdresseBlockchain()` et `signerSmartContract()`. Cela force le portefeuille classique (Euros/Dollars) à implémenter des méthodes blockchain vides qui ne lui servent à rien.
> *Consigne :* Découpez l'interface principale en une interface socle `IPortefeuilleDeBase`, et créez une interface spécifique `IWeb3Compatible` qui sera implémentée uniquement par les portefeuilles cryptos.

---

## Module 6 : [D] Dependency Inversion Principle - Principe d'Inversion des Dépendances (1h)
> *"Les modules de haut niveau ne doivent pas dépendre des modules de bas niveau. Les deux doivent dépendre d'abstractions."*

*   **Concept :** Découpler les couches applicatives en utilisant l'Injection de Dépendances (DI).
*   **Code Smell :** Instancier directement des classes concrètes externes avec le mot-clé `new` à l'intérieur de la logique métier.

> **💳 EXERCICE D'APPLICATION : PROJET FIL ROUGE - ÉTAPE D**
> **Objectif : Découpler le service de notification.**
> *Contexte :* Le `ServiceNotification` de votre Wallet instancie toujours "en dur" une classe externe `FournisseurSMSTwilio` (via un `new FournisseurSMSTwilio()`). Le produit vous demande désormais d'envoyer des alertes par Email pour les transactions importantes, et par Push mobile.
> *Consigne :* Inverser la dépendance. Créez une interface d'abstraction `INotifier` (ou `IMessagerie`). Modifiez le constructeur du `ServiceNotification` pour qu'il exige l'injection d'un objet implémentant `INotifier`, rendant ainsi le Wallet totalement agnostique de la technologie d'envoi utilisée.

---

## Module 7 : Conclusion et Exercices de Synthèse (2h)
*   **Résumé :** Comment ces 5 principes s'articulent et se renforcent mutuellement.
*   **Mise en garde :** Ne pas faire de sur-ingénierie (YAGNI, KISS). Appliquer SOLID de manière pragmatique.

*   **Exercices de Synthèse Globale :**
    1. **Audit de code Legacy :** Produire un mini-rapport listant toutes les violations des 5 principes SOLID sur un projet mal conçu.
    2. **Refactorisation Architecturale :** Réécrire intégralement le code Legacy pour qu'il soit conforme.
    3. **Conception "From Scratch" :** Concevoir sur papier l'architecture d'un système financier complexe (ex: plateforme de trading).
    4. **L'épreuve d'Évolutivité (Proof of Concept) :** Ajouter une nouvelle fonctionnalité complexe au projet de l'exercice 2.


---


# Correction du Projet Fil Rouge : Évolution du Wallet

Ce document présente la correction du projet fil rouge, étape par étape. À chaque module, nous faisons évoluer l'architecture pour respecter un nouveau principe SOLID.

---

## Module 0 : Le Monolithe (Anti-pattern)

### Description du Projet Fil Rouge
L'objectif de ce projet est de concevoir un système de **Portefeuille Numérique (Wallet)**. Ce système permet à un utilisateur de gérer son argent, d'effectuer des dépôts via différents moyens de paiement (Carte Bancaire, Virement, Crypto-monnaie), et de recevoir des notifications. L'application doit également conserver un historique des transactions. 

Dans ce premier module (Étape 0), nous simulons la façon dont l'application pourrait être initialement conçue : en regroupant toute la logique (règles métier, calcul des frais, sauvegarde en base de données, et envois de SMS) dans une seule et unique classe.

L'application démarre donc avec cette classe massive (`GestionWallet`).

### Diagramme Spécifique (Étape 0)
```mermaid
classDiagram
    class GestionWallet {
        +ajouterFonds(montant)
        +retirerFonds(montant)
        +calculerFrais(montant, methode)
        +sauvegarderEnBaseDeDonnees()
        +envoyerSmsConfirmation()
    }
```

### Diagramme Global (Étape 0)
```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Utilisateur {
        -nom
        -email
        -solde
    }
    class GestionWallet {
        +ajouterFonds(montant)
        +retirerFonds(montant)
        +calculerFrais(montant, methode)
        +sauvegarderEnBaseDeDonnees()
        +envoyerSmsConfirmation()
    }
    Main --> GestionWallet
    GestionWallet --> Utilisateur
```

### Code (Étape 0)
**PHP :**
```php
class Utilisateur {
    private float $solde = 0;
    public function __construct(private string $nom, private string $email, private string $telephone) {}
    public function getSolde(): float { return $this->solde; }
    public function setSolde(float $solde): void { $this->solde = $solde; }
    public function getEmail(): string { return $this->email; }
}

class GestionWallet {
    private array $transactions = []; // Stockage des données en mémoire

    public function effectuerDepot(Utilisateur $user, float $montant, string $methode) {
        $frais = $this->calculerFrais($montant, $methode);
        $this->ajouterFonds($user, $montant - $frais);
        $this->sauvegarderEnBaseDeDonnees($user, "Dépôt", $montant);
        $this->envoyerSmsConfirmation($user, "Dépôt de " . $montant . " validé.");
    }

    public function effectuerRetrait(Utilisateur $user, float $montant) {
        $this->retirerFonds($user, $montant);
        $this->sauvegarderEnBaseDeDonnees($user, "Retrait", $montant);
        $this->envoyerSmsConfirmation($user, "Retrait de " . $montant . " validé.");
    }

    private function calculerFrais(float $montant, string $methode): float {
        // Violation OCP : Si on ajoute "PAYPAL", il faut modifier ici
        if ($methode === 'CARTE') return $montant * 0.015;
        if ($methode === 'CRYPTO') return $montant * 0.02;
        return 0; // Virement
    }

    private function ajouterFonds(Utilisateur $user, float $montant) {
        // Violation SRP : La classe gère l'état du solde utilisateur
        $user->setSolde($user->getSolde() + $montant);
    }

    private function retirerFonds(Utilisateur $user, float $montant) {
        if ($montant > $user->getSolde()) throw new Exception("Solde insuffisant");
        $user->setSolde($user->getSolde() - $montant);
    }

    private function sauvegarderEnBaseDeDonnees(Utilisateur $user, string $type, float $montant) {
        // Violation SRP et DIP : La classe gère elle-même son stockage
        $this->transactions[] = "User: {$user->getEmail()} | Type: {$type} | Montant: {$montant}";
    }

    private function envoyerSmsConfirmation(Utilisateur $user, string $message) {
        // Violation SRP et DIP : Couplage fort avec un fournisseur SMS
        // echo "Envoi SMS via Twilio API ...";
    }
}

// --- Main ---
$user = new Utilisateur("Alice", "alice@email.com", "0600000000");
$gestionWallet = new GestionWallet();

while (true) {
    echo "\n=== MENU WALLET (MONOLITHE) ===\n";
    echo "Solde: " . $user->getSolde() . " €\n";
    echo "1. Déposer\n2. Retirer\n3. Quitter\nChoix : ";
    $choix = trim(fgets(STDIN));
    
    if ($choix === '3') {
        echo "Au revoir !\n";
        break;
    }
    
    if ($choix === '1') {
        echo "Montant du dépôt : ";
        $montant = (float)trim(fgets(STDIN));
        $gestionWallet->effectuerDepot($user, $montant, "CARTE");
        echo "=> Dépôt réussi !\n";
    } elseif ($choix === '2') {
        echo "Montant du retrait : ";
        $montant = (float)trim(fgets(STDIN));
        try {
            $gestionWallet->effectuerRetrait($user, $montant);
            echo "=> Retrait réussi !\n";
        } catch (Exception $e) {
            echo "=> Erreur : " . $e->getMessage() . "\n";
        }
    }
}
```
**Java :**
```java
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
```

> [!WARNING] Problèmes de cette implémentation
> - **Couplage fort** : `GestionWallet` s'occupe de tout (Base de données, SMS, règles métier).
> - **Difficile à tester** : Pour tester un simple dépôt, il faut envoyer un SMS ou écrire en base de données.
> - **Difficile à maintenir** : Tout changement impacte une seule classe énorme.
> 
> **Solution à venir (Module 2) :** Séparer ces responsabilités dans différentes classes selon le principe SRP (Single Responsibility Principle).

---

## Module 2 : [S] Principe de Responsabilité Unique (SRP)

On découpe la "God Class" en responsabilités métier bien distinctes.

### Diagramme Spécifique (Étape S)
```mermaid
classDiagram
    class Portefeuille {
        -solde: float
        +ajouter(montant: float)
        +retirer(montant: float)
    }
    class ServiceNotification
    class HistoriqueRepository
    class GestionnaireTransaction
    
    GestionnaireTransaction --> Portefeuille
    GestionnaireTransaction --> ServiceNotification
    GestionnaireTransaction --> HistoriqueRepository
```

### Diagramme Global (Étape S)
```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Portefeuille {
        -solde: float
        +getSolde(): float
        +ajouter(montant: float)
        +retirer(montant: float)
    }
    class ServiceNotification {
        +envoyerSms(user: Utilisateur, msg: String)
    }
    class HistoriqueRepository {
        -transactions: List
        +sauvegarder(user: Utilisateur, montant: float)
    }
    class GestionnaireTransaction {
        +effectuerDepot(portefeuille: Portefeuille, montant: float, user: Utilisateur)
        -calculerFrais(montant: float, methode: String): float
    }
    
    Main --> GestionnaireTransaction
    Main --> Portefeuille
    GestionnaireTransaction --> Portefeuille
    GestionnaireTransaction --> ServiceNotification
    GestionnaireTransaction --> HistoriqueRepository
```

### Code (Étape S)
**PHP :**
```php
class Portefeuille {
    private float $solde = 0;
    
    public function getSolde(): float { return $this->solde; }
    
    public function ajouter(float $montant): void { $this->solde += $montant; }
    
    public function retirer(float $montant): void {
        if ($montant > $this->solde) throw new Exception("Solde insuffisant");
        $this->solde -= $montant;
    }
}

class HistoriqueRepository {
    private array $transactions = [];
    public function sauvegarder(Utilisateur $user, float $montant): void {
        $this->transactions[] = "Action par {$user->getEmail()} d'un montant de {$montant}";
    }
}

class ServiceNotification {
    public function envoyerSms(Utilisateur $user, string $msg): void { /* Envoi SMS */ }
}

class GestionnaireTransaction {
    public function __construct(
        private ServiceNotification $notifService,
        private HistoriqueRepository $repo
    ) {}

    public function effectuerDepot(Portefeuille $portefeuille, float $montant, Utilisateur $user, string $methode) {
        $frais = $this->calculerFrais($montant, $methode);
        $portefeuille->ajouter($montant - $frais);
        $this->repo->sauvegarder($user, $montant);
        $this->notifService->envoyerSms($user, "Dépôt validé");
    }
    
    private function calculerFrais(float $montant, string $methode): float {
        // La gestion des frais est "en dur" (Violation OCP)
        if ($methode === 'CARTE') return $montant * 0.015;
        if ($methode === 'CRYPTO') return $montant * 0.02;
        return 0; 
    }
}

// --- Main ---
$user = new Utilisateur("Alice", "alice@email.com", "0600000000");
$portefeuille = new Portefeuille();
$repo = new HistoriqueRepository();
$notifService = new ServiceNotification();
$gestionnaire = new GestionnaireTransaction($notifService, $repo);

while (true) {
    echo "\n=== MENU WALLET (SRP) ===\n";
    echo "Solde du Portefeuille: " . $portefeuille->getSolde() . " €\n";
    echo "1. Déposer\n2. Quitter\nChoix : ";
    $choix = trim(fgets(STDIN));
    
    if ($choix === '2') {
        echo "Au revoir !\n";
        break;
    }
    
    if ($choix === '1') {
        echo "Montant du dépôt : ";
        $montant = (float)trim(fgets(STDIN));
        $gestionnaire->effectuerDepot($portefeuille, $montant, $user, "CARTE");
        echo "=> Dépôt réussi !\n";
    }
}
```

**Java :**
```java
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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
```

> [!WARNING] Problèmes de cette implémentation
> - **Code figé** : La méthode `calculerFrais` contient des "if/else" en dur pour gérer les méthodes de paiement.
> - **Risque de régression** : Si l'on souhaite ajouter le paiement PayPal, il faudra modifier le cœur de la classe `GestionnaireTransaction`, au risque d'introduire des bugs dans ce qui fonctionnait déjà.
> 
> **Solution à venir (Module 3) :** Fermer la classe à la modification mais l'ouvrir à l'extension en utilisant le polymorphisme selon le principe OCP (Open/Closed Principle).

---

## Module 3 : [O] Principe Ouvert / Fermé (OCP)

Le calcul des frais est extrait dans une interface `IMethodePaiement` pour éviter de modifier le `GestionnaireTransaction` lorsqu'on ajoute PayPal ou la Crypto.

### Diagramme Spécifique (Étape O)
```mermaid
classDiagram
    class IMethodePaiement {
        <<interface>>
        +calculerFrais(montant: float): float
    }
    class PaiementCarte
    class PaiementVirement
    class PaiementCrypto
    class GestionnaireTransaction
    
    GestionnaireTransaction --> IMethodePaiement
    IMethodePaiement <|.. PaiementCarte
    IMethodePaiement <|.. PaiementVirement
    IMethodePaiement <|.. PaiementCrypto
```

### Diagramme Global (Étape O)
```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Utilisateur {
        -nom: String
        -email: String
        -solde: float
    }
    class Portefeuille {
        -solde: float
        +getSolde(): float
        +ajouter(montant: float)
        +retirer(montant: float)
    }
    class ServiceNotification {
        +envoyerSms(user: Utilisateur, msg: String)
    }
    class HistoriqueRepository {
        -transactions: List
        +sauvegarder(user: Utilisateur, montant: float)
    }
    class IMethodePaiement {
        <<interface>>
        +calculerFrais(montant: float): float
    }
    class PaiementCarte {
        +calculerFrais(montant: float): float
    }
    class PaiementVirement {
        +calculerFrais(montant: float): float
    }
    class PaiementCrypto {
        +calculerFrais(montant: float): float
    }
    class GestionnaireTransaction {
        +effectuerDepot(portefeuille: Portefeuille, montant: float, user: Utilisateur, methode: IMethodePaiement)
    }
    
    Main --> GestionnaireTransaction
    Main --> PaiementCarte
    Main --> Portefeuille
    
    GestionnaireTransaction --> Portefeuille
    GestionnaireTransaction --> ServiceNotification
    GestionnaireTransaction --> HistoriqueRepository
    GestionnaireTransaction --> IMethodePaiement
    GestionnaireTransaction --> Utilisateur
    
    IMethodePaiement <|.. PaiementCarte
    IMethodePaiement <|.. PaiementVirement
    IMethodePaiement <|.. PaiementCrypto
```

### Code (Étape O)
**PHP :**
```php
interface IMethodePaiement {
    public function calculerFrais(float $montant): float;
}

class PaiementCarte implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return $montant * 0.015; }
}

class PaiementVirement implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return 0; }
}

class PaiementCrypto implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return $montant * 0.02; }
}

class Portefeuille {
    private float $solde = 0;
    public function getSolde(): float { return $this->solde; }
    public function ajouter(float $montant): void { $this->solde += $montant; }
    public function retirer(float $montant): void {
        if ($montant > $this->solde) throw new Exception("Solde insuffisant");
        $this->solde -= $montant;
    }
}

class HistoriqueRepository {
    private array $transactions = [];
    public function sauvegarder(Utilisateur $user, float $montant): void {
        $this->transactions[] = "Action par {$user->getEmail()} d'un montant de {$montant}";
    }
}

class ServiceNotification {
    public function envoyerSms(Utilisateur $user, string $msg): void { /* Envoi SMS */ }
}

class GestionnaireTransaction {
    public function __construct(
        private ServiceNotification $notifService,
        private HistoriqueRepository $repo
    ) {}

    public function effectuerDepot(Portefeuille $portefeuille, float $montant, Utilisateur $user, IMethodePaiement $methode) {
        $frais = $methode->calculerFrais($montant); // Polymorphisme (Respect OCP)
        $portefeuille->ajouter($montant - $frais);
        $this->repo->sauvegarder($user, $montant);
        $this->notifService->envoyerSms($user, "Dépôt validé");
    }
}

// --- Main ---
$user = new Utilisateur("Alice", "alice@email.com", "0600000000");
$portefeuille = new Portefeuille();
$repo = new HistoriqueRepository();
$notifService = new ServiceNotification();
$gestionnaire = new GestionnaireTransaction($notifService, $repo);

while (true) {
    echo "\n=== MENU WALLET (OCP) ===\n";
    echo "Solde: " . $portefeuille->getSolde() . " €\n";
    echo "1. Dépôt par Carte (1.5% frais)\n2. Dépôt par Virement (0% frais)\n3. Quitter\nChoix : ";
    $choix = trim(fgets(STDIN));
    
    if ($choix === '3') {
        echo "Au revoir !\n";
        break;
    }
    
    echo "Montant : ";
    $montant = (float)trim(fgets(STDIN));
    $methode = ($choix === '1') ? new PaiementCarte() : new PaiementVirement();
    
    $gestionnaire->effectuerDepot($portefeuille, $montant, $user, $methode);
    echo "=> Dépôt réussi !\n";
}
```

**Java :**
```java
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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

    public void effectuerDepot(Portefeuille portefeuille, float montant, Utilisateur user, IMethodePaiement methode) {
        float frais = methode.calculerFrais(montant); 
        portefeuille.ajouter(montant - frais);
        this.repo.sauvegarder(user, montant);
        this.notifService.envoyerSms(user, "Dépôt validé");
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
            System.out.println("\n=== MENU WALLET (OCP) ===");
            System.out.println("Solde: " + portefeuille.getSolde() + " €");
            System.out.println("1. Déposer via Carte");
            System.out.println("2. Déposer via Virement");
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
            
            IMethodePaiement methode = (choix == 1) ? new PaiementCarte() : new PaiementVirement();
            gestionnaire.effectuerDepot(portefeuille, montant, user, methode);
            System.out.println("=> Dépôt réussi !");
        }
        scanner.close();
    }
}
```

> [!WARNING] Problèmes de cette implémentation
> - **Incompatibilité conceptuelle** : Demain, si l'on souhaite créer un Portefeuille Crypto et qu'on le fait hériter d'un portefeuille classique, il héritera de la méthode `retirerAuxDistributeurs(montant)`.
> - **Erreurs à l'exécution** : Si le code appelle cette méthode sur un portefeuille Crypto, cela déclenchera une exception (ce qui brise la confiance dans l'héritage).
> 
> **Solution à venir (Module 4) :** Remplacer l'abstraction pour que le type parent puisse être substitué par ses enfants sans effet de bord, selon le principe LSP (Liskov Substitution Principle).

---

## Module 4 : [L] Principe de Substitution de Liskov (LSP)

On souhaite ajouter un `CryptoWallet`. Si on le fait hériter directement d'un Portefeuille classique possédant une méthode `retirerAuxDistributeurs()`, cela va créer une exception. On sépare donc les concepts à la racine.

### Diagramme Spécifique (Étape L)
```mermaid
classDiagram
    class PortefeuilleAbstrait { 
        <<abstract>> 
        #solde: float
    }
    class PortefeuilleFiat { 
        +retirerAuxDistributeurs(montant: float) 
    }
    class PortefeuilleCrypto { 
        +transfererSurBlockchain(adresse: String, montant: float) 
    }
    
    PortefeuilleAbstrait <|-- PortefeuilleFiat
    PortefeuilleAbstrait <|-- PortefeuilleCrypto
```

### Diagramme Global (Étape L)
```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Utilisateur {
        -nom: String
        -email: String
        -solde: float
    }
    class PortefeuilleAbstrait { 
        <<abstract>> 
        #solde: float
        +getSolde(): float 
        +ajouter(montant: float)
    }
    class PortefeuilleFiat { 
        +retirerAuxDistributeurs(montant: float) 
    }
    class PortefeuilleCrypto { 
        +transfererSurBlockchain(adresse: String, montant: float) 
    }
    class ServiceNotification {
        +envoyerSms(user: Utilisateur, msg: String)
    }
    class HistoriqueRepository {
        -transactions: List
        +sauvegarder(user: Utilisateur, montant: float)
    }
    class IMethodePaiement {
        <<interface>>
        +calculerFrais(montant: float): float
    }
    class PaiementCarte {
        +calculerFrais(montant: float): float
    }
    class PaiementVirement {
        +calculerFrais(montant: float): float
    }
    class PaiementCrypto {
        +calculerFrais(montant: float): float
    }
    class GestionnaireTransaction {
        +effectuerDepot(portefeuille: PortefeuilleAbstrait, montant: float, user: Utilisateur, methode: IMethodePaiement)
    }
    
    Main --> GestionnaireTransaction
    Main --> PaiementCarte
    Main --> PortefeuilleFiat
    Main --> PortefeuilleCrypto
    
    GestionnaireTransaction --> PortefeuilleAbstrait
    GestionnaireTransaction --> ServiceNotification
    GestionnaireTransaction --> HistoriqueRepository
    GestionnaireTransaction --> IMethodePaiement
    GestionnaireTransaction --> Utilisateur
    
    PortefeuilleAbstrait <|-- PortefeuilleFiat
    PortefeuilleAbstrait <|-- PortefeuilleCrypto
    
    IMethodePaiement <|.. PaiementCarte
    IMethodePaiement <|.. PaiementVirement
    IMethodePaiement <|.. PaiementCrypto
```

### Code (Étape L)
**PHP :**
```php
class Utilisateur {
    public function __construct(private string $nom, private string $email, private string $telephone) {}
    public function getEmail(): string { return $this->email; }
}

abstract class PortefeuilleAbstrait {
    protected float $solde = 0;
    public function getSolde(): float { return $this->solde; }
    public function ajouter(float $montant): void { $this->solde += $montant; }
}

class PortefeuilleFiat extends PortefeuilleAbstrait {
    public function retirerAuxDistributeurs(float $montant): void { 
        $this->solde -= $montant;
    }
}

class PortefeuilleCrypto extends PortefeuilleAbstrait {
    public function transfererSurBlockchain(string $adresse, float $montant): void { 
        $this->solde -= $montant;
    }
}

interface IMethodePaiement {
    public function calculerFrais(float $montant): float;
}
class PaiementCarte implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return $montant * 0.015; }
}
class PaiementVirement implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return 0; }
}
class PaiementCrypto implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return $montant * 0.02; }
}

class HistoriqueRepository {
    private array $transactions = [];
    public function sauvegarder(Utilisateur $user, float $montant): void {
        $this->transactions[] = "Action par {$user->getEmail()} d'un montant de {$montant}";
    }
}

class ServiceNotification {
    public function envoyerSms(Utilisateur $user, string $msg): void { /* Envoi SMS */ }
}

class GestionnaireTransaction {
    public function __construct(
        private ServiceNotification $notifService,
        private HistoriqueRepository $repo
    ) {}

    // Le paramètre devient PortefeuilleAbstrait pour supporter n'importe quel enfant sans casser le comportement
    public function effectuerDepot(PortefeuilleAbstrait $portefeuille, float $montant, Utilisateur $user, IMethodePaiement $methode) {
        $frais = $methode->calculerFrais($montant);
        $portefeuille->ajouter($montant - $frais);
        $this->repo->sauvegarder($user, $montant);
        $this->notifService->envoyerSms($user, "Dépôt validé");
    }
}

// --- Main ---
$user = new Utilisateur("Alice", "alice@email.com", "0600000000");
$repo = new HistoriqueRepository();
$notifService = new ServiceNotification();
$gestionnaire = new GestionnaireTransaction($notifService, $repo);

$walletFiat = new PortefeuilleFiat();
$walletCrypto = new PortefeuilleCrypto();

while (true) {
    echo "\n=== MENU WALLET (LSP) ===\n";
    echo "1. Opérer sur le Fiat (via Gestionnaire)\n2. Opérer sur la Crypto (Spécifique)\n3. Quitter\nChoix : ";
    $choix = trim(fgets(STDIN));
    
    if ($choix === '3') break;
    
    if ($choix === '1') {
        // Le gestionnaire accepte le Wallet Fiat car c'est un PortefeuilleAbstrait
        $gestionnaire->effectuerDepot($walletFiat, 100, $user, new PaiementCarte());
        $walletFiat->retirerAuxDistributeurs(50);
        echo "Solde Fiat : " . $walletFiat->getSolde() . " €\n";
    } elseif ($choix === '2') {
        // Le gestionnaire accepte le Wallet Crypto car c'est un PortefeuilleAbstrait
        $gestionnaire->effectuerDepot($walletCrypto, 100, $user, new PaiementCrypto());
        $walletCrypto->transfererSurBlockchain("0xABC123...", 30);
        echo "Solde Crypto : " . $walletCrypto->getSolde() . " BTC\n";
    }
}
```

**Java :**
```java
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

abstract class PortefeuilleAbstrait {
    protected float solde = 0;
    public float getSolde() { return solde; }
    public void ajouter(float montant) { this.solde += montant; }
}

class PortefeuilleFiat extends PortefeuilleAbstrait {
    public void retirerAuxDistributeurs(float montant) { 
        this.solde -= montant; 
    }
}

class PortefeuilleCrypto extends PortefeuilleAbstrait {
    public void transfererSurBlockchain(String adresse, float montant) { 
        this.solde -= montant;
    }
}

interface IMethodePaiement { float calculerFrais(float montant); }
class PaiementCarte implements IMethodePaiement { public float calculerFrais(float montant) { return montant * 0.015f; } }
class PaiementVirement implements IMethodePaiement { public float calculerFrais(float montant) { return 0f; } }
class PaiementCrypto implements IMethodePaiement { public float calculerFrais(float montant) { return montant * 0.02f; } }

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

    public void effectuerDepot(PortefeuilleAbstrait portefeuille, float montant, Utilisateur user, IMethodePaiement methode) {
        float frais = methode.calculerFrais(montant); 
        portefeuille.ajouter(montant - frais);
        this.repo.sauvegarder(user, montant);
        this.notifService.envoyerSms(user, "Dépôt validé");
    }
}

public class Main {
    public static void main(String[] args) {
        Utilisateur user = new Utilisateur("Alice", "alice@email.com", "0600000000");
        HistoriqueRepository repo = new HistoriqueRepository();
        ServiceNotification notifService = new ServiceNotification();
        GestionnaireTransaction gestionnaire = new GestionnaireTransaction(notifService, repo);

        PortefeuilleFiat walletFiat = new PortefeuilleFiat();
        PortefeuilleCrypto walletCrypto = new PortefeuilleCrypto();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running) {
            System.out.println("\n=== MENU WALLET (LSP) ===");
            System.out.println("1. Gérer le Wallet Fiat (via Gestionnaire)");
            System.out.println("2. Gérer le Wallet Crypto (via Gestionnaire)");
            System.out.println("3. Quitter");
            System.out.print("Choix : ");
            
            int choix = scanner.nextInt();
            if (choix == 3) {
                running = false;
                break;
            }
            
            if (choix == 1) {
                gestionnaire.effectuerDepot(walletFiat, 100f, user, new PaiementCarte());
                walletFiat.retirerAuxDistributeurs(50f);
                System.out.println("Solde Fiat : " + walletFiat.getSolde() + " €");
            } else if (choix == 2) {
                gestionnaire.effectuerDepot(walletCrypto, 100f, user, new PaiementCrypto());
                walletCrypto.transfererSurBlockchain("0xABC123...", 30f);
                System.out.println("Solde Crypto : " + walletCrypto.getSolde() + " BTC");
            }
        }
        scanner.close();
    }
}
```

> [!WARNING] Problèmes de cette implémentation
> - **Classes de base massives** : Si l'on place toutes les méthodes liées aux portefeuilles (ex: `getAdresseBlockchain()`, `ajouterFonds()`, etc.) dans une seule abstraction globale, les portefeuilles Fiat seront obligés d'implémenter `getAdresseBlockchain()` même si ça n'a aucun sens pour eux.
> - **Pollution de code** : Cela force à créer des méthodes vides ou lançant des exceptions.
> 
> **Solution à venir (Module 5) :** Découper les fonctionnalités en petites interfaces spécialisées (une pour l'argent, une pour le Web3) selon le principe ISP (Interface Segregation Principle).

---

## Module 5 : [I] Principe de Ségrégation des Interfaces (ISP)

Pour manipuler nos portefeuilles, nous créons des interfaces fines plutôt qu'une interface géante `IPortefeuilleGlobal`.

### Diagramme Spécifique (Étape I)
```mermaid
classDiagram
    class IPortefeuille {
        <<interface>>
        +getSolde(): float
        +ajouterFonds(montant: float)
        +retirerFonds(montant: float)
    }
    class IWeb3Compatible {
        <<interface>>
        +getAdresseBlockchain(): String
    }
    class PortefeuilleFiat
    class PortefeuilleCrypto
    
    IPortefeuille <|.. PortefeuilleFiat
    IPortefeuille <|.. PortefeuilleCrypto
    IWeb3Compatible <|.. PortefeuilleCrypto
```

### Diagramme Global (Étape I)
```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Utilisateur {
        -nom: String
        -email: String
        -solde: float
    }
    class IPortefeuille {
        <<interface>>
        +getSolde(): float
        +ajouterFonds(montant: float)
        +retirerFonds(montant: float)
    }
    class IWeb3Compatible {
        <<interface>>
        +getAdresseBlockchain(): String
    }
    class PortefeuilleFiat { 
        -solde: float
        +getSolde(): float
        +ajouterFonds(montant: float) 
        +retirerFonds(montant: float) 
    }
    class PortefeuilleCrypto { 
        -solde: float
        +getSolde(): float
        +ajouterFonds(montant: float) 
        +retirerFonds(montant: float) 
        +getAdresseBlockchain(): String
    }
    class ServiceNotification {
        +envoyerSms(user: Utilisateur, msg: String)
    }
    class HistoriqueRepository {
        -transactions: List
        +sauvegarder(user: Utilisateur, montant: float)
    }
    class IMethodePaiement {
        <<interface>>
        +calculerFrais(montant: float): float
    }
    class PaiementCarte {
        +calculerFrais(montant: float): float
    }
    class PaiementVirement {
        +calculerFrais(montant: float): float
    }
    class PaiementCrypto {
        +calculerFrais(montant: float): float
    }
    class GestionnaireTransaction {
        +effectuerDepot(portefeuille: IPortefeuille, montant: float, user: Utilisateur, methode: IMethodePaiement)
    }
    
    Main --> GestionnaireTransaction
    Main --> PaiementCarte
    Main --> PortefeuilleFiat
    Main --> PortefeuilleCrypto
    
    GestionnaireTransaction --> IPortefeuille
    GestionnaireTransaction --> ServiceNotification
    GestionnaireTransaction --> HistoriqueRepository
    GestionnaireTransaction --> IMethodePaiement
    GestionnaireTransaction --> Utilisateur
    
    IPortefeuille <|.. PortefeuilleFiat
    IPortefeuille <|.. PortefeuilleCrypto
    IWeb3Compatible <|.. PortefeuilleCrypto
    
    IMethodePaiement <|.. PaiementCarte
    IMethodePaiement <|.. PaiementVirement
    IMethodePaiement <|.. PaiementCrypto
```

### Code (Étape I)
**PHP :**
```php
interface IPortefeuille {
    public function ajouterFonds(float $montant): void;
    public function retirerFonds(float $montant): void;
}

interface IWeb3Compatible {
    public function getAdresseBlockchain(): string;
}

class PortefeuilleFiat implements IPortefeuille {
    public function ajouterFonds(float $montant): void { /* ... */ }
    public function retirerFonds(float $montant): void { /* ... */ }
}

class PortefeuilleCrypto implements IPortefeuille, IWeb3Compatible {
    public function ajouterFonds(float $montant): void { /* ... */ }
    public function retirerFonds(float $montant): void { /* ... */ }
    public function getAdresseBlockchain(): string { return "0x123..."; }
}

// --- Main ---
$walletFiat = new PortefeuilleFiat();
$walletCrypto = new PortefeuilleCrypto();

while (true) {
    echo "\n=== MENU WALLET (ISP) ===\n";
    echo "1. Consulter Adresse Crypto\n2. Quitter\nChoix : ";
    $choix = trim(fgets(STDIN));
    if ($choix === '2') break;
    
    if ($choix === '1') {
        echo "Adresse Web3 : " . $walletCrypto->getAdresseBlockchain() . "\n";
    }
}
```

**Java :**
```java
import java.util.Scanner;

interface IPortefeuille {
    void ajouterFonds(float montant);
    void retirerFonds(float montant);
}

// Interface séparée uniquement pour ceux qui supportent le Web3
interface IWeb3Compatible {
    String getAdresseBlockchain();
}

class PortefeuilleFiat implements IPortefeuille {
    public void ajouterFonds(float montant) { /* ... */ }
    public void retirerFonds(float montant) { /* ... */ }
}

class PortefeuilleCrypto implements IPortefeuille, IWeb3Compatible {
    public void ajouterFonds(float montant) { /* ... */ }
    public void retirerFonds(float montant) { /* ... */ }
    public String getAdresseBlockchain() { return "0x123..."; }
}

public class Main {
    public static void main(String[] args) {
        IPortefeuille walletFiat = new PortefeuilleFiat();
        IWeb3Compatible walletCrypto = new PortefeuilleCrypto();
        
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running) {
            System.out.println("\n=== MENU WALLET (ISP) ===");
            System.out.println("1. Afficher Adresse Web3 Crypto");
            System.out.println("2. Quitter");
            System.out.print("Choix : ");
            
            int choix = scanner.nextInt();
            if (choix == 2) {
                running = false;
                break;
            }
            if (choix == 1) {
                System.out.println("Adresse Web3 : " + walletCrypto.getAdresseBlockchain());
            }
        }
        scanner.close();
    }
}
```

> [!WARNING] Problèmes de cette implémentation
> - **Dépendances vers les détails** : `ServiceNotification` instancie et utilise potentiellement en dur un `EmailNotifier` ou un système d'envoi de SMS spécifique.
> - **Manque de flexibilité** : Si la politique de l'entreprise change et qu'il faut utiliser des notifications Push, il faudra réécrire la logique interne du `ServiceNotification`.
> 
> **Solution à venir (Module 6) :** Inverser le sens des dépendances pour que le haut niveau (le service) ne dépende plus du bas niveau (l'email/SMS) mais d'une abstraction, selon le principe DIP (Dependency Inversion Principle).

---

## Module 6 : [D] Principe d'Inversion des Dépendances (DIP) et Architecture Finale

Le `ServiceNotification` était couplé en dur à l'envoi de SMS. On introduit `INotifier` pour permettre l'injection d'email ou de push.

### Diagrammes Finaux (Use Case & Séquence)

```mermaid
flowchart LR
    User((Utilisateur)) --> UC2(Déposer Fonds)
    UC2 -.->|include| UC4(Calculer Frais Polymorphes)
    UC2 -.->|include| UC5(Alerte via INotifier)
```

```mermaid
sequenceDiagram
    participant M as Main
    participant GT as GestionTransaction
    participant MP as PaiementCarte (IMethodePaiement)
    participant PF as Portefeuille (IPortefeuille)
    participant SN as ServiceNotification
    participant N as EmailNotifier (INotifier)

    M->>GT: effectuerDepot(portefeuille, 100, carte, user)
    GT->>MP: calculerFrais(montant)
    MP-->>GT: frais
    GT->>PF: ajouterFonds(montantNet)
    GT->>SN: notifier(user, message)
    SN->>N: envoyer(email, message)
```

### Diagramme Spécifique (Architecture SOLID)
```mermaid
classDiagram
    class INotifier {
        <<interface>>
        +envoyer(destinataire: String, message: String)
    }
    class EmailNotifier {
        +envoyer(destinataire: String, message: String)
    }
    class ServiceNotification {
        +alerterClient(user: Utilisateur, msg: String)
    }
    
    ServiceNotification --> INotifier
    INotifier <|.. EmailNotifier
```

### Diagramme Global (Architecture SOLID)

```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Utilisateur {
        -nom: String
        -email: String
        -solde: float
    }
    class IPortefeuille {
        <<interface>>
        +getSolde(): float
        +ajouterFonds(montant: float)
        +retirerFonds(montant: float)
    }
    class IWeb3Compatible {
        <<interface>>
        +getAdresseBlockchain(): String
    }
    class PortefeuilleFiat { 
        -solde: float
        +getSolde(): float
        +ajouterFonds(montant: float) 
        +retirerFonds(montant: float) 
    }
    class PortefeuilleCrypto { 
        -solde: float
        +getSolde(): float
        +ajouterFonds(montant: float) 
        +retirerFonds(montant: float) 
        +getAdresseBlockchain(): String
    }
    class INotifier {
        <<interface>>
        +envoyer(destinataire: String, message: String)
    }
    class EmailNotifier {
        +envoyer(destinataire: String, message: String)
    }
    class ServiceNotification {
        +alerterClient(user: Utilisateur, msg: String)
    }
    class HistoriqueRepository {
        -transactions: List
        +sauvegarder(user: Utilisateur, montant: float)
    }
    class IMethodePaiement {
        <<interface>>
        +calculerFrais(montant: float): float
    }
    class PaiementCarte {
        +calculerFrais(montant: float): float
    }
    class PaiementVirement {
        +calculerFrais(montant: float): float
    }
    class PaiementCrypto {
        +calculerFrais(montant: float): float
    }
    class GestionnaireTransaction {
        +effectuerDepot(portefeuille: IPortefeuille, montant: float, user: Utilisateur, methode: IMethodePaiement)
    }
    
    Main --> GestionnaireTransaction
    Main --> PaiementCarte
    Main --> PortefeuilleFiat
    Main --> PortefeuilleCrypto
    Main --> EmailNotifier
    
    GestionnaireTransaction --> IPortefeuille
    GestionnaireTransaction --> ServiceNotification
    GestionnaireTransaction --> HistoriqueRepository
    GestionnaireTransaction --> IMethodePaiement
    GestionnaireTransaction --> Utilisateur
    
    ServiceNotification --> INotifier
    INotifier <|.. EmailNotifier
    
    IPortefeuille <|.. PortefeuilleFiat
    IPortefeuille <|.. PortefeuilleCrypto
    IWeb3Compatible <|.. PortefeuilleCrypto
    
    IMethodePaiement <|.. PaiementCarte
    IMethodePaiement <|.. PaiementVirement
    IMethodePaiement <|.. PaiementCrypto
```

### Code Final Complet (Étape D)

**PHP :**
```php
class Utilisateur {
    public function __construct(private string $nom, private string $email, private string $telephone) {}
    public function getEmail(): string { return $this->email; }
}

interface IPortefeuille {
    public function getSolde(): float;
    public function ajouterFonds(float $montant): void;
    public function retirerFonds(float $montant): void;
}

interface IWeb3Compatible {
    public function getAdresseBlockchain(): string;
}

class PortefeuilleFiat implements IPortefeuille {
    private float $solde = 0;
    public function getSolde(): float { return $this->solde; }
    public function ajouterFonds(float $montant): void { $this->solde += $montant; }
    public function retirerFonds(float $montant): void { $this->solde -= $montant; }
}

class PortefeuilleCrypto implements IPortefeuille, IWeb3Compatible {
    private float $solde = 0;
    public function getSolde(): float { return $this->solde; }
    public function ajouterFonds(float $montant): void { $this->solde += $montant; }
    public function retirerFonds(float $montant): void { $this->solde -= $montant; }
    public function getAdresseBlockchain(): string { return "0x123..."; }
}

interface IMethodePaiement {
    public function calculerFrais(float $montant): float;
}
class PaiementCarte implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return $montant * 0.015; }
}
class PaiementVirement implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return 0; }
}
class PaiementCrypto implements IMethodePaiement {
    public function calculerFrais(float $montant): float { return $montant * 0.02; }
}

class HistoriqueRepository {
    private array $transactions = [];
    public function sauvegarder(Utilisateur $user, float $montant): void {
        $this->transactions[] = "Action par {$user->getEmail()} d'un montant de {$montant}";
    }
}

interface INotifier {
    public function envoyer(string $destinataire, string $message): void;
}

class EmailNotifier implements INotifier {
    public function envoyer(string $destinataire, string $message): void { /* Envoi Email */ }
}

class ServiceNotification {
    public function __construct(private INotifier $notifier) {}

    public function alerterClient(Utilisateur $user, string $msg): void {
        $this->notifier->envoyer($user->getEmail(), $msg);
    }
}

class GestionnaireTransaction {
    public function __construct(
        private ServiceNotification $notifService,
        private HistoriqueRepository $repo
    ) {}

    public function effectuerDepot(IPortefeuille $portefeuille, float $montant, Utilisateur $user, IMethodePaiement $methode) {
        $frais = $methode->calculerFrais($montant);
        $portefeuille->ajouterFonds($montant - $frais);
        $this->repo->sauvegarder($user, $montant);
        $this->notifService->alerterClient($user, "Dépôt validé");
    }
}

// --- Main ---
$user = new Utilisateur("Alice", "alice@email.com", "0600000000");
$notifier = new EmailNotifier(); // On peut échanger facilement avec un SmsNotifier
$service = new ServiceNotification($notifier);
$repo = new HistoriqueRepository();
$gestionnaire = new GestionnaireTransaction($service, $repo);
$portefeuille = new PortefeuilleFiat();

while (true) {
    echo "\n=== MENU WALLET (DIP - FINAL) ===\n";
    echo "1. Dépôt (Carte)\n2. Quitter\nChoix : ";
    $choix = trim(fgets(STDIN));
    if ($choix === '2') break;
    
    if ($choix === '1') {
        echo "Montant : ";
        $montant = (float)trim(fgets(STDIN));
        $gestionnaire->effectuerDepot($portefeuille, $montant, $user, new PaiementCarte());
        echo "=> Dépôt finalisé ! Solde: " . $portefeuille->getSolde() . " €\n";
    }
}
```

**Java :**
```java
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
    void ajouterFonds(float montant);
    void retirerFonds(float montant);
}

interface IWeb3Compatible {
    String getAdresseBlockchain();
}

class PortefeuilleFiat implements IPortefeuille {
    private float solde = 0;
    public float getSolde() { return solde; }
    public void ajouterFonds(float montant) { this.solde += montant; }
    public void retirerFonds(float montant) { this.solde -= montant; }
}

class PortefeuilleCrypto implements IPortefeuille, IWeb3Compatible {
    private float solde = 0;
    public float getSolde() { return solde; }
    public void ajouterFonds(float montant) { this.solde += montant; }
    public void retirerFonds(float montant) { this.solde -= montant; }
    public String getAdresseBlockchain() { return "0x123..."; }
}

interface IMethodePaiement { float calculerFrais(float montant); }
class PaiementCarte implements IMethodePaiement { public float calculerFrais(float montant) { return montant * 0.015f; } }
class PaiementVirement implements IMethodePaiement { public float calculerFrais(float montant) { return 0f; } }
class PaiementCrypto implements IMethodePaiement { public float calculerFrais(float montant) { return montant * 0.02f; } }

class HistoriqueRepository {
    private List<String> transactions = new ArrayList<>();
    public void sauvegarder(Utilisateur user, float montant) {
        transactions.add("Action par " + user.getEmail() + " : " + montant);
    }
}

interface INotifier {
    void envoyer(String destinataire, String message);
}

class EmailNotifier implements INotifier {
    public void envoyer(String destinataire, String message) { /* Envoi Email */ }
}

class ServiceNotification {
    private INotifier notifier;

    public ServiceNotification(INotifier notifier) {
        this.notifier = notifier;
    }

    public void alerterClient(Utilisateur user, String msg) {
        this.notifier.envoyer(user.getEmail(), msg);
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
        portefeuille.ajouterFonds(montant - frais);
        this.repo.sauvegarder(user, montant);
        this.notifService.alerterClient(user, "Dépôt validé");
    }
}

public class Main {
    public static void main(String[] args) {
        Utilisateur user = new Utilisateur("Alice", "alice@email.com", "+33612345678");
        IPortefeuille wallet = new PortefeuilleFiat(); // Ou PortefeuilleCrypto
        INotifier notifier = new EmailNotifier();
        HistoriqueRepository repo = new HistoriqueRepository();
        ServiceNotification service = new ServiceNotification(notifier);
        GestionnaireTransaction gestionnaire = new GestionnaireTransaction(service, repo);
        
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while(running) {
            System.out.println("\n=== MENU WALLET (DIP - FINAL) ===");
            System.out.println("Solde: " + wallet.getSolde() + " €");
            System.out.println("1. Faire un dépôt via Carte Bancaire (frais: 1.5%)");
            System.out.println("2. Faire un dépôt via Virement (frais: 0%)");
            System.out.println("3. Quitter");
            System.out.print("Votre choix : ");
            
            int choix = scanner.nextInt();
            
            if (choix == 3) {
                running = false;
                System.out.println("Au revoir !");
                break;
            }
            
            System.out.print("Entrez le montant à déposer : ");
            float montant = scanner.nextFloat();
            
            IMethodePaiement methode = null;
            if (choix == 1) {
                methode = new PaiementCarte();
            } else if (choix == 2) {
                methode = new PaiementVirement();
            } else {
                System.out.println("Choix invalide.");
                continue;
            }
            
            try {
                gestionnaire.effectuerDepot(wallet, montant, user, methode);
                System.out.println("=> Dépôt réussi !");
            } catch (Exception e) {
                System.out.println("=> Erreur lors du dépôt : " + e.getMessage());
            }
        }
        
        scanner.close();
    }
}
```

> [!TIP] Conclusion : Les avantages de l'architecture finale
> - **Maintenabilité** : Chaque classe fait une seule chose, le code est facile à lire et à modifier.
> - **Évolutivité** : On peut rajouter de nouvelles méthodes de paiement, de nouveaux types de portefeuilles ou de nouveaux systèmes de notification sans jamais modifier le code existant.
> - **Testabilité** : Il est désormais très facile de "Mocker" un `INotifier` ou une `IMethodePaiement` pour écrire des tests unitaires rapides et fiables.
