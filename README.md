# Projet opérationnel

API REST avec Spring Boot : clients, commandes et produits.

Un client passe des commandes, une commande contient des lignes (`order_details`), chaque ligne porte sur un produit.

## Lancer

- MySQL en local avec une base `test` (voir `src/main/resources/application.properties`)
- Lancer `DemoApplication` depuis IntelliJ
- Tests : `mvn test` (ils utilisent une base H2 en mémoire, pas besoin de MySQL)

## Endpoints

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/api/clients` | lister les clients |
| GET | `/api/clients/{id}` | un client |
| GET | `/api/clients/{id}/orders` | commandes d'un client |
| POST | `/api/clients` | ajouter |
| PUT | `/api/clients/{id}` | modifier |
| DELETE | `/api/clients/{id}` | supprimer |
| GET / POST | `/api/products` | lister / ajouter |
| GET / PUT / DELETE | `/api/products/{id}` | voir / modifier / supprimer |
| GET / POST | `/api/orders` | lister / ajouter |
| GET / PUT / DELETE | `/api/orders/{id}` | voir / modifier / supprimer |
| GET | `/api/order-details` | lister les lignes |
| POST | `/api/order-details/order/{orderId}` | ajouter une ligne à une commande |
| GET / PUT / DELETE | `/api/order-details/{id}` | voir / modifier / supprimer une ligne |

## Exemple

```json
POST /api/orders
{
  "client": { "id": 1 },
  "details": [
    { "product": { "id": 1 }, "quantite": 2 },
    { "product": { "id": 2 }, "quantite": 3 }
  ]
}
```

`quantity` et `totalPrice` de la commande sont calculés à partir des lignes. Le `prix` d'une ligne est le prix du produit au moment de la commande.

Un client qui a des commandes ou un produit déjà commandé ne peut pas être supprimé (409).
