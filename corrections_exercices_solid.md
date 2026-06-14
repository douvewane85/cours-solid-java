# Corrections des Exercices SOLID

Ce document présente l'**Architecture Finale** (qui respecte l'ensemble des 5 principes SOLID simultanément) pour les deux exercices proposés.

---

## Correction de l'Exercice 1 : Gestionnaire de Commandes E-commerce

L'architecture finale résout tous les problèmes du monolithe initial :
- **SRP** : `InventoryManager`, `InvoiceGenerator`, `NotificationService`.
- **OCP** : L'interface `IDiscountStrategy` permet d'ajouter des promos sans toucher au code existant.
- **LSP** : `PhysicalProduct` et `DigitalProduct` héritent de `Product` mais gèrent leur "stock" de manière transparente.
- **ISP** : L'interface `IShippable` isole la méthode `calculateShippingCost()` uniquement pour les produits physiques.
- **DIP** : `OrderManager` dépend d'abstractions (`INotifier`, `IInvoiceService`), pas des classes concrètes.

### Code Final en PHP

```php
<?php

// --- Entités (LSP et ISP) ---
abstract class Product {
    public function __construct(public string $name, public float $price) {}
    abstract public function canFulfill(int $quantity): bool;
    abstract public function consume(int $quantity): void;
}

interface IShippable {
    public function calculateShippingCost(): float;
}

class PhysicalProduct extends Product implements IShippable {
    public function __construct(string $name, float $price, private int $stock) {
        parent::__construct($name, $price);
    }
    public function canFulfill(int $quantity): bool { return $this->stock >= $quantity; }
    public function consume(int $quantity): void { $this->stock -= $quantity; }
    public function calculateShippingCost(): float { return 5.99; } // Frais de port fixes
}

class DigitalProduct extends Product {
    public function canFulfill(int $quantity): bool { return true; } // Stock infini
    public function consume(int $quantity): void { /* Rien à consommer */ }
}

// --- Stratégies de Réduction (OCP) ---
interface IDiscountStrategy {
    public function applyDiscount(float $total): float;
}

class NoDiscount implements IDiscountStrategy {
    public function applyDiscount(float $total): float { return $total; }
}

class VipDiscount implements IDiscountStrategy {
    public function applyDiscount(float $total): float { return $total * 0.80; }
}

// --- Services Spécifiques (SRP et DIP) ---
interface IInvoiceService {
    public function generate(string $email, float $total): void;
}

class PdfInvoiceGenerator implements IInvoiceService {
    public function generate(string $email, float $total): void {
        echo "Génération de la facture PDF pour {$email} d'un montant de {$total}€\n";
    }
}

interface INotifier {
    public function send(string $email, string $message): void;
}

class EmailNotifier implements INotifier {
    public function send(string $email, string $message): void {
        echo "Email envoyé à {$email} : {$message}\n";
    }
}

class InventoryManager {
    public function processInventory(Product $product, int $quantity): void {
        if (!$product->canFulfill($quantity)) throw new Exception("Stock insuffisant.");
        $product->consume($quantity);
    }
}

// --- Orchestrateur (SRP) ---
class OrderManager {
    public function __construct(
        private InventoryManager $inventory,
        private IInvoiceService $invoiceService,
        private INotifier $notifier
    ) {}

    public function processOrder(Product $product, int $quantity, IDiscountStrategy $discount, string $userEmail) {
        // 1. Inventaire
        $this->inventory->processInventory($product, $quantity);

        // 2. Prix
        $subTotal = $product->price * $quantity;
        if ($product instanceof IShippable) {
            $subTotal += $product->calculateShippingCost();
        }
        $finalTotal = $discount->applyDiscount($subTotal);

        // 3. Facturation & Notification
        $this->invoiceService->generate($userEmail, $finalTotal);
        $this->notifier->send($userEmail, "Commande de {$finalTotal}€ confirmée.");
    }
}
```

### Code Final en Java

```java
// Interfaces (OCP, ISP, DIP)
interface IDiscountStrategy { float applyDiscount(float total); }
interface IShippable { float calculateShippingCost(); }
interface IInvoiceService { void generate(String email, float total); }
interface INotifier { void send(String email, String message); }

abstract class Product {
    public String name;
    public float price;
    public Product(String name, float price) { this.name = name; this.price = price; }
    public abstract boolean canFulfill(int quantity);
    public abstract void consume(int quantity);
}

class PhysicalProduct extends Product implements IShippable {
    private int stock;
    public PhysicalProduct(String name, float price, int stock) {
        super(name, price); this.stock = stock;
    }
    public boolean canFulfill(int quantity) { return this.stock >= quantity; }
    public void consume(int quantity) { this.stock -= quantity; }
    public float calculateShippingCost() { return 5.99f; }
}

class DigitalProduct extends Product {
    public DigitalProduct(String name, float price) { super(name, price); }
    public boolean canFulfill(int quantity) { return true; }
    public void consume(int quantity) { /* Rien à consommer */ }
}

// Implémentations concrètes
class VipDiscount implements IDiscountStrategy {
    public float applyDiscount(float total) { return total * 0.80f; }
}

class PdfInvoiceGenerator implements IInvoiceService {
    public void generate(String email, float total) {
        System.out.println("Génération PDF pour " + email + " : " + total + "€");
    }
}

class EmailNotifier implements INotifier {
    public void send(String email, String message) {
        System.out.println("Email envoyé à " + email + " : " + message);
    }
}

class InventoryManager {
    public void processInventory(Product product, int quantity) throws Exception {
        if (!product.canFulfill(quantity)) throw new Exception("Stock insuffisant.");
        product.consume(quantity);
    }
}

class OrderManager {
    private InventoryManager inventory;
    private IInvoiceService invoiceService;
    private INotifier notifier;

    public OrderManager(InventoryManager inventory, IInvoiceService invoiceService, INotifier notifier) {
        this.inventory = inventory; this.invoiceService = invoiceService; this.notifier = notifier;
    }

    public void processOrder(Product product, int quantity, IDiscountStrategy discount, String userEmail) throws Exception {
        inventory.processInventory(product, quantity);
        
        float subTotal = product.price * quantity;
        if (product instanceof IShippable) {
            subTotal += ((IShippable) product).calculateShippingCost();
        }
        float finalTotal = discount.applyDiscount(subTotal);

        invoiceService.generate(userEmail, finalTotal);
        notifier.send(userEmail, "Commande de " + finalTotal + "€ confirmée.");
    }
}
```

---

## Correction de l'Exercice 2 : Système Domotique (Smart Home)

L'architecture finale résout tous les problèmes du monolithe initial :
- **SRP** : La logique est déléguée aux objets eux-mêmes ou à des contrôleurs dédiés.
- **OCP** : La boucle `turnOffAll` parcourt une liste `IDevice`. Ajouter un appareil ne demande aucune modification du cœur de `SmartHomeApp`.
- **LSP** : L'Alarme n'implémente pas l'extinction forcée (`turnOff()`) de la même manière qu'une ampoule, empêchant la faille de sécurité.
- **ISP** : `ISwitchable` (On/Off) est séparé de `IReadable` (Lecture seule). Un thermostat est lisible, une ampoule est switchable.
- **DIP** : `SmartHomeApp` gère une liste d'interfaces `IDevice`, sans connaître les marques concrètes.

### Code Final en PHP

```php
<?php

// --- Interfaces Ségréguées (ISP et DIP) ---
interface IDevice {
    public function getName(): string;
}

interface ISwitchable extends IDevice {
    public function turnOn(): void;
    public function turnOff(): void;
}

interface IReadable extends IDevice {
    public function readData(): string;
}

// --- Appareils (LSP) ---
class SmartLight implements ISwitchable {
    public function __construct(private string $room) {}
    public function getName(): string { return "Lumière ({$this->room})"; }
    public function turnOn(): void { echo "{$this->getName()} ALLUMÉE\n"; }
    public function turnOff(): void { echo "{$this->getName()} ÉTEINTE\n"; }
}

class ThermostatSensor implements IReadable {
    public function getName(): string { return "Thermostat Salon"; }
    public function readData(): string { return "22.5°C"; }
}

class SecurityAlarm implements ISwitchable {
    public function getName(): string { return "Alarme de Sécurité"; }
    public function turnOn(): void { echo "{$this->getName()} ARMÉE\n"; }
    public function turnOff(): void { 
        // LSP : Ne peut pas être éteinte passivement dans la boucle globale.
        echo "Erreur: {$this->getName()} nécessite un code PIN pour être désarmée.\n"; 
    }
}

// --- Orchestrateur (SRP et OCP) ---
class SmartHomeApp {
    /** @var IDevice[] */
    private array $devices = [];

    public function addDevice(IDevice $device) {
        $this->devices[] = $device;
    }

    public function turnOffAll() {
        echo "--- Lancement de la routine: Nuit Paisible ---\n";
        foreach ($this->devices as $device) {
            if ($device instanceof ISwitchable) {
                // Polymorphisme: Chaque appareil gère sa propre extinction.
                // L'alarme refusera de s'éteindre grâce au LSP.
                $device->turnOff();
            }
        }
    }
    
    public function getHomeStatus() {
        echo "--- Statut de la Maison ---\n";
        foreach ($this->devices as $device) {
            if ($device instanceof IReadable) {
                echo "{$device->getName()} indique : {$device->readData()}\n";
            }
        }
    }
}
```

### Code Final en Java

```java
import java.util.ArrayList;
import java.util.List;

// Interfaces Ségréguées
interface IDevice { String getName(); }
interface ISwitchable extends IDevice { void turnOn(); void turnOff(); }
interface IReadable extends IDevice { String readData(); }

// Appareils
class SmartLight implements ISwitchable {
    private String room;
    public SmartLight(String room) { this.room = room; }
    public String getName() { return "Lumière (" + room + ")"; }
    public void turnOn() { System.out.println(getName() + " ALLUMÉE"); }
    public void turnOff() { System.out.println(getName() + " ÉTEINTE"); }
}

class ThermostatSensor implements IReadable {
    public String getName() { return "Thermostat Salon"; }
    public String readData() { return "22.5°C"; }
}

class SecurityAlarm implements ISwitchable {
    public String getName() { return "Alarme de Sécurité"; }
    public void turnOn() { System.out.println(getName() + " ARMÉE"); }
    public void turnOff() { 
        System.out.println("Erreur: " + getName() + " nécessite un code PIN pour être désarmée."); 
    }
}

// Orchestrateur
class SmartHomeApp {
    private List<IDevice> devices = new ArrayList<>();

    public void addDevice(IDevice device) {
        devices.add(device);
    }

    public void turnOffAll() {
        System.out.println("--- Lancement de la routine: Nuit Paisible ---");
        for (IDevice device : devices) {
            if (device instanceof ISwitchable) {
                ((ISwitchable) device).turnOff();
            }
        }
    }

    public void getHomeStatus() {
        System.out.println("--- Statut de la Maison ---");
        for (IDevice device : devices) {
            if (device instanceof IReadable) {
                System.out.println(device.getName() + " indique : " + ((IReadable) device).readData());
            }
        }
    }
}
```
