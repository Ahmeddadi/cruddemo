## 1. JPA, Hibernate et Spring Data JPA

| Technologie | Nature | Rôle |
|---|---|---|
| **JPA** (Jakarta Persistence) | **Spécification** | Définit les interfaces, les annotations et les règles (`@Entity`, `EntityManager`, JPQL) |
| **Hibernate** | **Implémentation** | Applique JPA, génère le SQL et s'appuie sur JDBC |
| **Spring Data JPA** | **Orchestration** (couche d'abstraction) | S'appuie sur un fournisseur JPA et génère l'implémentation des repositories (`JpaRepository`) |

Chaîne d'appel : Spring Data JPA → API JPA → Hibernate → JDBC → base de données.

## 2. Pourquoi `@Transactional` ?

`save`, `update` et `delete` modifient les données avec `persist`, `merge` ou `remove`. Avec l'`EntityManager` géré par Spring, ces opérations exigent une transaction, sinon une `TransactionRequiredException` est levée. Il en va de même pour une suppression groupée en JPQL avec `executeUpdate()`, souvent utilisée dans `deleteAll`.

La transaction garantit l'**atomicité** : les modifications sont toutes validées (*commit*) ou toutes annulées (*rollback*). Par défaut, Spring annule en cas de `RuntimeException` ou d'`Error`.

`findById` et `findAll` ne font que lire, et JPA n'impose pas de transaction pour ces lectures simples. On peut tout de même utiliser `@Transactional(readOnly = true)`, par exemple pour regrouper plusieurs lectures ou charger des relations *lazy*. Cela concerne un DAO écrit à la main : les repositories Spring Data JPA rendent déjà leurs méthodes de lecture héritées transactionnelles en lecture seule.

## 3. `persist(entity)` et `merge(entity)`

| | `persist` | `merge` |
|---|---|---|
| Usage habituel | Nouvelle entité | Réattacher l'état d'une entité détachée (accepte aussi une nouvelle) |
| Effet | L'objet passé devient **managed** | Son état est **copié** dans une instance managed |
| Retour | Rien (`void`) | L'instance **managed** |
| Objet passé en paramètre | Devient managed | Ne devient pas managed s'il était nouveau ou détaché |

```java
Student managed = entityManager.merge(student);
managed.setLastName("Ali");    // changement suivi par JPA
student.setLastName("Sidi");   // non suivi si student était nouveau ou détaché
```

Si l'objet est déjà managed, `merge` renvoie cette même instance. Appeler `persist` sur une entité détachée provoque une erreur, immédiatement ou au *flush* ou au *commit*.

## 4. JPQL et SQL

**SQL** manipule les tables et les colonnes. **JPQL** manipule les entités, leurs attributs et leurs relations.

```java
TypedQuery<Student> query = entityManager.createQuery(
    "FROM Student WHERE lastName = :theData", Student.class);
query.setParameter("theData", "Ali");
```

Ici, `Student` désigne **l'entité** (par défaut, le nom de la classe) et `lastName` son **attribut**, même si la table s'appelle `student` et la colonne `last_name`. Hibernate traduit la requête en SQL.

La forme qui commence directement par `FROM` est un raccourci accepté par Hibernate. La forme JPQL classique, la plus portable, est `SELECT s FROM Student s WHERE s.lastName = :theData`.

## 5. Paramètre nommé ou concaténation

Version dangereuse :

```java
"FROM Student WHERE lastName = '" + theData + "'"
```

Une saisie comme `' OR '1'='1` change la logique de la requête et peut renvoyer tous les étudiants : c'est une **injection JPQL**.

Avec `:theData` et `setParameter`, la valeur est traitée comme une **donnée**, jamais comme une partie de la requête. On évite aussi les erreurs de guillemets, et le code est plus lisible. Un paramètre ne peut toutefois pas remplacer un nom d'entité ou d'attribut.

## 6. Rôle de `@Repository`

`@Repository` déclare un bean détectable par le *component scanning* et indique qu'il appartient à la couche d'accès aux données.

Il active aussi la **traduction des exceptions** : Spring convertit les exceptions de persistance en exceptions de la hiérarchie `DataAccessException`, par exemple `DataIntegrityViolationException`. Elles sont *unchecked*, et le reste de l'application dépend moins du fournisseur de persistance. Ce mécanisme repose sur `PersistenceExceptionTranslationPostProcessor`, configuré automatiquement par Spring Boot.

## 7. Pourquoi pas `remove(new Student(5))` ?

`remove` attend une entité **managed**. Un objet créé avec `new` n'est pas suivi par le contexte de persistance, même s'il porte un id existant. Selon l'état que le fournisseur lui attribue, la suppression est ignorée ou une `IllegalArgumentException` est levée.

Il faut d'abord récupérer l'entité, dans la même transaction :

```java
@Transactional
public void delete(Integer id) {
    Student student = entityManager.find(Student.class, id);
    if (student != null) {
        entityManager.remove(student);
    }
}
```

La suppression est envoyée à la base au *flush*, au plus tard avant le *commit*.

## 8. Valeurs de `spring.jpa.hibernate.ddl-auto`

| Valeur | Au démarrage | À l'arrêt propre |
|---|---|---|
| `none` | Aucune action sur le schéma | Aucune |
| `validate` | Vérifie que le schéma correspond au mapping, sans le modifier ; échoue en cas d'écart détecté | Aucune |
| `update` | Tente d'adapter le schéma, surtout par des ajouts ; ne gère pas de façon fiable les renommages ni les migrations de données | Aucune |
| `create` | **Supprime puis recrée** les tables des entités | Les tables restent |
| `create-drop` | Crée le schéma, en supprimant d'abord l'existant | **Supprime** le schéma créé, à la fermeture de Hibernate |

