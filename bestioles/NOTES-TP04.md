- **Le `compose.yaml` de start.spring.io (étape 2)** : le fichier proposé par *Explore* tire l'image `latest` et utilise des noms génériques, ce qui n'est pas ce qu'on veut. Je ne l'ai donc pas repris et j'ai écrit celui du cours, avec `mariadb:12.3`.

- **Démarrer sans aucune entité (étape 5)** : je m'attendais à ce que `validate` bloque le démarrage. En fait, ça démarre sans problème : comme il n'y a aucune entité, Hibernate n'a rien à comparer avec le schéma.

- **Les refus de `validate` (étape 6)** : `validate` compare mes entités avec le schéma que Flyway a créé. Quand il refuse, c'est donc l'entité que je dois corriger, jamais le SQL. Ce qui demandait de l'attention :
  - les noms de colonnes en snake_case, par exemple `commonName` qui correspond à `common_name` ;
  - `Sex`, qui doit être stocké en texte (`@Enumerated(EnumType.STRING)`) puisque la colonne est un `VARCHAR(1)` ;
  - le `@ManyToMany` de `Person.animals`, qui s'appuie sur la table de jointure `person_animals`.

- **`verify` qui échoue alors que `spring-boot:run` marche (étape 7)** : la cause est que Docker Compose Support est désactivé par défaut pendant les tests (`spring.docker.compose.skip.in-tests=true`). Mes tests `@SpringBootTest` se retrouvaient donc sans base de données. J'ai mis `spring.docker.compose.skip.in-tests=false` dans `src/test/resources/application.properties` et je n'ai supprimé aucun test. Le bilan est maintenant `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`, puis `BUILD SUCCESS`.

- **`color` renommé en `couleur` (étape 8)** : la base n'a pas de colonne `couleur`, donc `validate` refuse de démarrer en signalant une colonne manquante dans la table `animal`.

- **L'encodage de `V2__donnees.sql`** : dans le fichier, `Tigré` apparaît sous la forme `TigrÃ©`. C'est un problème d'encodage (du UTF-8 relu avec un mauvais encodage), qui n'a rien à voir avec `validate`. Je dois vérifier si c'est déjà comme ça dans le fichier fourni.

