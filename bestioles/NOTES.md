# Mes notes — Bestioles (TP 01 à 06)

Projet généré sur start.spring.io, Spring Boot **4.1.3** (l'énoncé disait 4.1.2, je garde 4.1.3).
Je lance Maven avec `.\mvnw.cmd` (`mvn` n'est pas reconnu sous Windows).

---

## TP 01 — Démarrer

**Étape 2 — dépendances du `pom.xml`** (à ce moment-là : 5, aucune n'a de `<version>`)

| artifactId | scope |
| ---------- | ----- |
| `spring-boot-starter-actuator` | compile |
| `spring-boot-starter-webmvc` | compile |
| `spring-boot-devtools` | runtime, optional |
| `spring-boot-starter-actuator-test` | test |
| `spring-boot-starter-webmvc-test` | test |

Les versions viennent du parent `spring-boot-starter-parent`.

**Étape 4 — test**
- Prédiction : le test démarre le contexte Spring, il échoue si la config est mauvaise.
- Résultat : `Tests run: 1, Failures: 0` puis `BUILD SUCCESS`.

**Étapes 5 et 6 — lancement et santé**
- `spring-boot:run` écoute sur **8080** (pas 8081). Démarrage en 2,5 s.
- `/actuator/health` : `{"groups":["liveness","readiness"],"status":"UP"}`

**Étape 8 — `/hello`**
- Prédictions : `?name=Lea` donne `Bonjour, Lea !` ; sans paramètre et `?name=` vide donnent `Bonjour, monde !`.
- Résultat : les trois sont justes.

**Étape 9 — rechargement à chaud**
- J'ai mis `Salut`, puis `.\mvnw.cmd -q compile` sans arrêter l'appli : `Salut, Lea !`.
- Redémarrage 0,858 s contre 2,536 s au début : DevTools ne recrée que le classloader, pas la JVM.

**Étape 10 — classe principale déplacée**
- Prédiction : `/hello` répond 404.
- Résultat : `404 Not Found`. `BestiolesApplication` est dans `.app`, et le scan ne regarde que son package et ses sous-packages, donc `HelloController` (dans `.web`) est introuvable.
- Au début je croyais que c'était le contrôleur qui avait bougé, c'était faux. Je remets la classe, `verify` repasse.

**Étape 11 — `--debug`** (jar lancé avec `--debug`, sortie dans `debug.txt`, ajouté au `.gitignore`)
- `DispatcherServletAutoConfiguration` s'applique : la classe `DispatcherServlet` est là et c'est une appli web.
- `JacksonAutoConfiguration` : déclenchée par `tools.jackson.databind.json.JsonMapper`.
- Prédiction : `DataSourceAutoConfiguration` est dans `Negative matches`. **Faux** : elle n'apparaît nulle part, il n'y a pas de JDBC dans le jar. Je pense que Spring ne l'évalue pas, mais je n'ai pas vérifié.

**Étapes 12 à 14 — jar**
- 42 jars dans `BOOT-INF/lib/`, pas de devtools (prédiction juste). Taille : 22 073 498 octets.
- Manifeste : `Main-Class: ...JarLauncher` (lancé par `java -jar`), `Start-Class: ...BestiolesApplication` (ma classe).
- Avec le jar, l'appli démarre sur le thread `main` (4,18 s). Avec `spring-boot:run` c'était `restartedMain` : c'est DevTools, absent du jar.

**Pièges**
- Port 8080 par défaut, pas 8081.
- Classe principale mal placée : 404.
- DevTools ne recharge rien sans compilation.
- `debug.txt` à ignorer avant de commiter.

---

## TP 02 — Injection et conflits

**Étapes 1 et 2.** `Notifier` (méthode `send`) et `EmailNotifier` en `@Component` : il écrit seulement dans les logs. `AdoptionService` reçoit un `Notifier` et une `Clock` dans son constructeur (champs `final`), renvoie la date d'adoption.

**Étape 3 — pas de `Clock`**
- Prédiction : l'appli ne démarre pas, il n'y a pas de bean `Clock`.
- Résultat : `Parameter 1 of constructor in ...AdoptionService required a bean of type 'java.time.Clock' that could not be found.`
- Juste. Le paramètre 1 est le deuxième (on compte depuis 0). Maven affiche quand même `BUILD SUCCESS` alors que l'appli n'a pas démarré.

**Étape 4.** `HorlogeConfig` avec un `@Bean` `Clock` sur `Europe/Paris`. `verify` : `BUILD SUCCESS`.

**Étape 6 — `/actuator/beans`**
- `adoptionService` dépend de `emailNotifier` et `clock`.
- `clock` (`Clock$SystemClock`) dépend de `horlogeConfig`, qui le crée.
- Piège : un relancement a échoué car le port 8081 était déjà pris.

**Étape 7 — deux notifiers**
- J'ajoute `SmsNotifier`. Résultat : `required a single bean, but 2 were found: emailNotifier, smsNotifier`.
- Spring ne sait pas choisir. Le message parle aussi de `-parameters`, je ne l'ai pas vérifié ici.

**Étapes 10, 11 et 13**
- `@Primary` sur `EmailNotifier` : c'est le choix par défaut.
- Prédiction : `adoptionService` dépend de `emailNotifier` et `clock`. Juste.
- `verify` : `Tests run: 1, Failures: 0`, `BUILD SUCCESS`.

**Autres injections.** `RappelService` avec `@Qualifier("smsNotifier")` : dépend de `smsNotifier`. `AlerteService` reçoit une `List<Notifier>` : dépend de `emailNotifier` et `smsNotifier`.

**Étape 14 — dépendance circulaire**
- `Chenil` demande un `Soigneur` et `Soigneur` demande un `Chenil`.
- Prédiction : l'appli ne démarre pas. Juste : `The dependencies of some of the beans in the application context form a cycle` (`chenil` ↔ `soigneur`).
- Ces classes ne sont plus dans le projet.

**À compléter :** la partie sur le nom de bean avec une majuscule (je ne l'ai pas notée).

---

## TP 03 — Configuration typée

**Étape 1.** J'ajoute `spring-boot-starter-validation` (scope compile) : 6 dépendances.

**Étapes 2 à 4.** Config `bestioles.refuge` dans `application.yaml`, record `RefugeProperties` validé, `AffichageRefuge` l'affiche au démarrage.
- Prédiction et résultat : `>>> Refuge des Bestioles : 30 places`.

**Étape 5 — `capacite-max: 0`**
- Prédiction : la validation refuse le démarrage, la position montre le `0`.
- Résultat (extrait) :

```text
Property: bestioles.refuge.capaciteMax
Value: "0"
Origin: class path resource [application.yaml] - 8:19
Reason: doit être supérieur ou égal à 1
```

- `8:19` est bien la valeur `0` dans mon yaml.

**Étape 6 — `capacite-max: trente`**
- Prédiction : la conversion en entier échoue avant la validation.
- Résultat (extrait) : `Failed to bind properties under 'bestioles.refuge.capacite-max' to int` ... `NumberFormatException: For input string: "trente"`.
- Différence avec l'étape 5 : ici `Property` est la clé yaml `capacite-max` et l'erreur est une conversion. Avant, c'était `capaciteMax` et une validation.

**Étape 7.** Le bloc `management` passe dans `application-dev.yaml` : `beans` n'est exposé qu'en `dev`.

**Étapes 12 et 13 — priorité** (toutes mes prédictions étaient justes)

| Lancement | Résultat |
| --------- | -------- |
| profil par défaut | 30 places |
| `dev` | `(dev) : 5 places` |
| `dev` + variable `BESTIOLES_REFUGE_CAPACITEMAX=12` | 12 places |
| `dev` + argument `--bestioles.refuge.capacite-max=7` | 7 places |
| `dev` + variable 12 + argument 7 | 7 places |

Ordre : argument > variable d'environnement > fichier du profil > `application.yaml`.

**Étape 8 — `ConsoleNotifier` en `dev`** : `adoptionService` → `emailNotifier`, `clock` ; `rappelService` → `smsNotifier` ; `alerteService` → `emailNotifier`, `smsNotifier`, `consoleNotifier`. Prédiction juste.

**Étape 9 — pas d'e-mail en `dev`**
- `dev` : `adoptionService` → `consoleNotifier`, `clock` ; `alerteService` → `consoleNotifier`, `smsNotifier`.
- Sans profil : l'e-mail est revenu et prioritaire. Prédiction juste.

**Étape 10.** `emailNotifier` dépend du bean `bestioles.refuge-org.sebsy.bestioles.config.RefugeProperties`. Juste.

**Étape 11 — profil `prod`**
- Sans `BESTIOLES_CONTACT_EMAIL`, le démarrage échoue : `Property: bestioles.refuge.emailContact`, `Value: "${BESTIOLES_CONTACT_EMAIL}"`, `Reason: doit être une adresse électronique syntaxiquement correcte`.
- La variable absente laisse le texte `${...}`, qui n'est pas un e-mail, donc `@Email` refuse.
- Avec la variable : ça démarre, et `/actuator/beans` répond 404 en `prod`.

**Étape 15.** `SPRING_PROFILES_ACTIVE=dev` sans argument : `>>> Refuge (dev) : 5 places`. La variable active bien le profil.

**Étape 14.** Une recherche de `datasource` dans `src` ne trouve rien : pas de base de données à ce stade.

---

## TP 04 — Mapper l'existant (base de données)

- **Étape 2 — `compose.yaml`** : celui de start.spring.io tire `latest` avec des noms génériques. Je ne l'ai pas gardé, j'ai écrit celui du cours avec `mariadb:12.3`.
- **Étape 5 — démarrer sans entité** : je pensais que `validate` bloquerait. Non, ça démarre : sans entité, Hibernate n'a rien à comparer.
- **Étape 6 — refus de `validate`** : il compare mes entités au schéma créé par Flyway. Si ça refuse, je corrige l'**entité**, jamais le SQL. Points d'attention :
  - noms de colonnes en snake_case (`commonName` pour `common_name`) ;
  - `Sex` en texte : `@Enumerated(EnumType.STRING)` (colonne `VARCHAR(1)`) ;
  - `Person.animals` en `@ManyToMany` sur la table `person_animals`.
- **Étape 7 — `verify` échoue mais `spring-boot:run` marche** : Docker Compose est désactivé pendant les tests (`spring.docker.compose.skip.in-tests=true`). J'ai mis `false` dans `src/test/resources/application.properties`, sans supprimer de test. Résultat : `Tests run: 6, Failures: 0`, `BUILD SUCCESS`.
- **Étape 8 — `color` renommé en `couleur`** : `validate` refuse de démarrer, il manque une colonne `couleur` dans `animal`.
- **Encodage** : `Tigré` est correct dans `V2__donnees.sql` (vérifié). Dans la console Windows, `é` peut s'afficher mal : c'est le terminal.

---

## TP 05 — Requêtes dérivées et `@Query`

Fait : les 4 repositories et `DemoRequetes` (profil `requetes`). Les 18 requêtes s'affichent sans erreur.
La prédiction de l'étape 4 n'a pas été écrite avant le lancement : je relève le SQL après coup.

| # | Méthode | Résultat | SQL (partie utile) |
| - | ------- | -------- | ------------------ |
| 1 | `findFirstByCommonName("Chat")` | `Species[1, Chat]` | `where common_name=? limit ?` |
| 2 | `findByLatinNameContainingIgnoreCase("LUPUS")` | Chien | `upper(latin_name) like upper(?)` |
| 3 | `findByLastnameOrFirstname("Martin","Karim")` | Lea Martin, Karim Benali | `lastname=? or firstname=?` |
| 4 | `findByAgeGreaterThanEqual(30)` | Henri Lamarque, Karim Benali | `age>=?` |
| 5 | `findByActiveTrue()` | 4 personnes | `active=true` |
| 6 | `findBySpecies(Chat)` | Mia, Nala, Tigrou | `species_id=?` (pas de jointure) |
| 7 | `findBySpeciesCommonName("Lapin")` | Caramel, Pomme | `join species ... common_name=?` |
| 8 | `findByColorIn("Roux","Gris")` | Caramel, Pomme | `color in (?,?)` |
| 9 | `countBySex(F)` | 3 | `count(id) ... sex=?` |
| 10 | `findAllOrderedByCommonName()` | Chat, Chien, Lapin | `order by common_name` |
| 11 | `findByCommonNameLike("C%")` | Chat, Chien | `common_name like ...` |
| 12 | `findByAgeBetweenOrdered(25,40)` | Sofia Rossi, Karim Benali | `age between ? and ? order by age` |
| 13 | `findByNameStartingWithNative("Ca")` | Caramel | `name like concat(?, '%')` (natif) |
| 14 | `findBySexAndSpeciesCommonNameAndColorIsNotNull(M, Chien)` | Rex | `join species ... color is not null` |
| 15 | `findMaleWithKnownColorQuery(M, Chien)` | Rex | même SQL que la 14 |
| 16 | `findOwnersOf(Mia)` | Lea Martin, Karim Benali | `exists(select 1 from person_animals ...)` |
| 17 | `findWithoutOwner()` | Caramel | `not exists(... exists(... person_animals ...))` |
| 18 | `hasOwner(Mia)` | true | `count(id)>0 ... exists(...)` |

À retenir :
- `Containing` : les `%` ne sont pas dans le SQL, ils sont dans la valeur liée (`%LUPUS%`).
- Étape 10 : dérivée et `@Query` donnent le même SQL. Je garderais la `@Query`, le nom de méthode devient trop long avec 3 critères.
- Étape 13 : `findWithoutOwner` a 2 sous-requêtes imbriquées. `person` apparaît car seule `Person` connaît l'association, il faut passer par elle.
- Depuis le TP 06, la ligne 5 affiche `TupleBackedMap` (projection `NomComplet`). Les données sont bonnes, c'est seulement l'affichage.

Pas fait : étape 7 (fautes de champ et de colonne), étape 9 (`findByLastName`), prédiction de l'étape 12, « Pour aller plus loin ».

---

## TP 06 — Projections et pagination

### Socle

| # | Appel | Requêtes prédites | Obtenues | Résultat |
| - | ----- | ----------------- | -------- | -------- |
| 1 | `findByAgeLessThan(40)`, page 0, 2 par page | 2 | 2 | Karim, Lea ; 2 pages, 3 au total |
| 2 | `findByAgeLessThan(60)`, page 0, 10 par page | 1 | 1 | 4 au total |
| 3 | `findAll`, page 1, 2 par page | 2 | 2 | Nala, Oscar ; 4 pages, 7 au total |
| 4 | `findBySpeciesCommonName("Chat")` en `Slice` | 1 | 1 | Mia, Nala ; `hasNext` = true |

- `Page` fait un `COUNT` pour le total (sauf offset 0 et contenu plus petit que la page).
- `Slice` n'en fait pas : il lit une ligne de plus pour savoir s'il y a une suite.
- Avec `TRACE` (étape 5) : `Page` lie la taille (2 ou 10), `Slice` lie taille + 1 (3).

### Approfondissement

Mes prédictions des étapes 7, 10 et 11 sont aussi dans `NOTES-TP6.md`.

**Étape 7 — `NomComplet`**
- Prédiction : le SQL lit seulement `firstname` et `lastname`. Avec `@Value`, Spring charge toute l'entité, `mdp` compris.
- Résultat : juste. `select p1_0.firstname,p1_0.lastname ... where p1_0.active=true`. Avec `@Value` (retirée ensuite) : 7 colonnes, dont `mdp`.

**Étape 8 — `compterParEspece()`** : Chat 3, Chien 2, Lapin 2. `count(a)` devient `count(a1_0.id)`.

**Étape 9 — ex-aequo** : sans tri secondaire, l'ordre Chien/Lapin n'est pas garanti (un run a donné Lapin avant Chien). J'ajoute `s.commonName` en tri secondaire : Chien puis Lapin.

**Étape 10 — lapins sans espèce chargée**
- Prédiction : `LazyInitializationException` au `getSpecies().getCommonName()`.
- Résultat : juste (`Could not initialize proxy [Species#3] - no session`). `species` est LAZY et la session est fermée après le repository.

**Étape 11 — `@EntityGraph`**
- Prédiction : une seule requête avec jointure sur `species`. Juste : Rex, Caramel, Oscar, Tigrou.
- Différence avec l'étape 10 : les colonnes `s1_0.id`, `common_name`, `latin_name` sont dans le `select`, donc pas de proxy.

**Étape 12 — Page, Slice ou List ?**
- Écran admin « page 3 sur 12 » : `Page`, il faut le total.
- Fil d'animaux qui charge la suite : `Slice`, pas de `COUNT`.
- Liste déroulante des espèces : `List`, il n'y en a que 3.


TP7 nouveau sans redaction

1.