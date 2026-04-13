# Ecole du Cinéma de Toulouse — Application Desktop JavaFX

Projet 2 — Application desktop de statistiques et de gestion  
Stack : Java 25 / JavaFX / Gson / HTTPS

---

## Prérequis

- Java 25.0.1 (LTS)
- JavaFX (inclus dans le projet)
- **Le Projet 1 (API Node.js) doit être lancé** sur https://localhost:3001 avec npm run dev

---

## Dépendance obligatoire

Cette application consomme l'API REST du Projet 1.  
**Il est impératif de lancer le Projet 1 avant de démarrer cette application.**

---

## Lancement

1. Ouvrir le projet dans VSCode (ou un IDE compatible Java)
2. Lancer via **Run > Start Debugging** 

> L'application désactive automatiquement la vérification SSL pour accepter le certificat auto-signé du Projet 1 en local.

---

## Connexion

Utiliser les mêmes identifiants que le Projet 1.  

Rôle | Username | Mot de passe 

Admin | *anaismartins* | *mdp1* 
Formateur | *merylstreep* | *mdp4* 
Apprenant | *camilledupont* | *mdp2* 

L'application redirige automatiquement vers le bon dashboard selon le rôle connecté.

Rôle | Dashboard 

Admin | Statistiques globales, inscriptions, taux de présence, répartitions des utilisateurs 
Formateur | Cours, apprenants, notes, répartition 
Apprenant | Formation, moyenne générale, taux de présence, répartition des notes, cours 

---

## Structure du projet

```
src/app/
├── controller/   → Contrôleurs JavaFX (logique des écrans)
├── model/        → Classes Java représentant les données de l'API
├── service/      → Appels HTTP vers l'API + calculs statistiques
├── util/         → SessionUser (session), SSLUtil (certificat)
├── view/         → Fichiers FXML (interfaces graphiques)
└── Main.java     → Point d'entrée de l'application
```

---

## Fonctionnalités

- Authentification via l'API du Projet 1 (token JWT)
- Dashboard Admin : KPIs (apprenants, formateurs, formations, présence), graphiques inscrits par formation, tableau des dernières inscriptions, répartition des utilisateurs
- Dashboard Formateur : matière enseignée, nombre d'apprenants, moyenne promotion, tableau des cours, tableau des apprenants avec avis, graphique répartition des notes
- Dashboard Apprenant : formation suivie, moyenne générale, taux de présence, graphiques notes et moyennes par matière
