# Devis et factures

Petit outil de devis et de factures pour freelances. Back Spring Boot, front React.

Projet personnel avec des données de démonstration fictives.

## Fonctionnalités

- Clients : ajout, liste, suppression
- Devis et factures avec plusieurs lignes (description, quantité, prix HT, TVA)
- Totaux HT, TVA et TTC calculés et arrondis au centime
- Statuts : brouillon, envoyé, accepté, refusé, payé
- Transformation d'un devis accepté en facture
- Export PDF de chaque document (OpenPDF)

## Technologies

- Backend : Java 11, Spring Boot 2.7, Spring Data JPA, base H2 en mémoire, OpenPDF
- Frontend : React 18, Vite, Vitest, Testing Library

## Lancer le projet

Backend (http://localhost:8080) :

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Le profil `demo` charge quelques clients et documents fictifs. La base est en mémoire : tout est remis à zéro à chaque démarrage.

Frontend (http://localhost:5173) :

```bash
cd frontend
npm install
npm run dev
```

Si l'API est sur un autre port : `VITE_API_URL=http://localhost:8089/api npm run dev`.

## Tests

```bash
cd backend && mvn test      # 7 tests
cd frontend && npm test     # 6 tests
```

## API

| Méthode | URL | Rôle |
| --- | --- | --- |
| GET, POST | /api/clients | lister, créer |
| DELETE | /api/clients/{id} | supprimer |
| GET, POST | /api/documents | lister, créer |
| PATCH | /api/documents/{id}/statut | changer le statut |
| POST | /api/documents/{id}/facture | créer la facture d'un devis accepté |
| GET | /api/documents/{id}/pdf | télécharger le PDF |

## Captures d'écran

Interface :

![Documents](docs/5-documents.png)

Export PDF d'un devis :

![PDF](docs/7-devis-pdf.png)

## Limites

Projet de démonstration : pas d'authentification, pas de base persistante, pas de numérotation légale certifiée.
