# Notes — TP 01 Démarrer Bestioles

J'ai généré mon projet sur **start.spring.io** avec **Spring Boot 4.1.3**. L'énoncé demande 4.1.2, mais le générateur m'a fourni 4.1.3, que je conserve.

## Étape 2 — Dépendances du `pom.xml`

Dans mon `pom.xml`, il y a 5 dépendances. Aucune n'a de balise `<version>`.

| # | artifactId | scope | À quoi ça sert |
| - | ---------- | ----- | -------------- |
| 1 | `spring-boot-starter-actuator` | (aucun, donc `compile`) | Sondes de santé et métriques (`/actuator/...`) |
| 2 | `spring-boot-starter-webmvc` | (aucun, donc `compile`) | Serveur web et contrôleurs REST |
| 3 | `spring-boot-devtools` | `runtime`, `optional` | Redémarrage automatique en développement |
| 4 | `spring-boot-starter-actuator-test` | `test` | Outils de test pour l'actuator |
| 5 | `spring-boot-starter-webmvc-test` | `test` | Outils de test pour le web |

Les versions ne sont donc pas dans mon pom. Elles viennent du parent `spring-boot-starter-parent` 4.1.3, qui les range dans `dependencyManagement`. Le plugin `spring-boot-maven-plugin` prend aussi sa version dans ce parent.

## Étape 4 — Prédiction

Je pense que ce test démarre le contexte Spring de l'application. Il passe si Spring démarre sans erreur, et il échoue si quelque chose est mal configuré au démarrage.

Résultat obtenu (copié tel quel) :

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Étape 5 — Lancement

Je lance l'application avec `.\mvnw.cmd spring-boot:run`. Le serveur démarre sur le port 8080, et pas sur le 8081 de l'énoncé. Je n'ai rien changé pour l'instant :

```
2026-12-03T11:41:17.697+01:00  INFO 37092 --- [bestioles] [  restartedMain] o.sebsy.bestioles.BestiolesApplication   : Started BestiolesApplication in 2.536 seconds (process running for 3.047)
```

## Étape 6 — Sonde de santé

Je teste la sonde de santé avec `curl.exe localhost:8080/actuator/health` et j'obtiens :

```
{"groups":["liveness","readiness"],"status":"UP"}
```

## Étape 8 — Prédictions

- `?name=Lea` : je pense que la réponse sera `Bonjour, Lea !`.
- sans paramètre : je pense que la réponse sera `Bonjour, monde !`, car `monde` est la valeur par défaut.
- `?name=` (vide) : je pense que la réponse sera `Bonjour, monde !`, car le paramètre est vide, donc Spring prend la valeur par défaut.

Réponses obtenues (copiées telles quelles) :

```
Bonjour, Lea !
Bonjour, monde !
Bonjour, monde !
```

## Étape 9 — Rechargement à chaud

J'ai remplacé `Bonjour` par `Salut`, recompilé avec `.\mvnw.cmd -q compile` sans arrêter l'application, puis appelé `/hello?name=Lea` :

```
Salut, Lea !
```

Ligne de redémarrage relevée dans mon premier terminal :

```
2026-12-03T11:53:36.445+01:00  INFO 37864 --- [bestioles] [  restartedMain] o.sebsy.bestioles.BestiolesApplication   : Started BestiolesApplication in 0.858 seconds (process running for 96.983)
```

Pour finir, je remets `Bonjour` et je recompile.

Ce que j'en comprends : au premier démarrage, Spring a mis 2,5 s, et la JVM tournait déjà depuis 3,0 s. Au rechargement, DevTools ne recrée que le classloader de mon application, pas la JVM. Le redémarrage ne prend donc que 0,9 s, alors que « process running » compte depuis le lancement de la JVM (97 s).

## Étape 10 — Prédiction

- Je pense que `curl -i localhost:8081/hello` répondra `HTTP/1.1 404 Not Found`, parce que Spring ne trouvera plus `HelloController` au démarrage.

Après avoir déplacé `BestiolesApplication`, je relance l'application sur le port 8080 et j'exécute `curl -i localhost:8080/hello` :

```
HTTP/1.1 404
Content-Type: application/json
{"timestamp":"...","status":404,"error":"Not Found","message":"No static resource hello.","path":"/hello"}
```

Ce qui s'est passé : `BestiolesApplication` est maintenant dans `org.sebsy.bestioles.app`. Le component scan de `@SpringBootApplication` ne regarde que son package et ses sous-packages. `HelloController` est dans `org.sebsy.bestioles.web`, donc Spring ne le trouve pas et ne l'enregistre pas. Au début, je pensais que c'était le contrôleur qui avait bougé. C'était faux : c'est la classe principale qui a changé de package.

Je remets `BestiolesApplication` dans `org.sebsy.bestioles`, puis `.\mvnw.cmd verify` repasse : `BUILD SUCCESS`.

## Étape 11 — Rapport `--debug`

Je construis le jar avec `.\mvnw.cmd package`, puis je le lance avec `java -jar target\bestioles-0.0.1-SNAPSHOT.jar --debug --server.port=8081`, sortie redirigée vers `debug.txt` (681 lignes). J'ajoute `debug.txt` au `.gitignore`.

1. Bloc de `DispatcherServletAutoConfiguration` :

```
   DispatcherServletAutoConfiguration matched:
      - @ConditionalOnClass found required class 'org.springframework.web.servlet.DispatcherServlet' (OnClassCondition)
      - found 'session' scope (OnWebApplicationCondition)
```

Elle s'applique parce que la classe `DispatcherServlet` est présente (grâce au starter webmvc) et que l'application est une application web.

2. Classe qui a déclenché `JacksonAutoConfiguration` : `tools.jackson.databind.json.JsonMapper`.

```
   JacksonAutoConfiguration matched:
      - @ConditionalOnClass found required class 'tools.jackson.databind.json.JsonMapper' (OnClassCondition)
```

3. Prédiction : je pense que `DataSourceAutoConfiguration` sera dans la section `Negative matches`, car mon projet n'a pas de base de données.

Résultat : une recherche de `datasource`, `jdbc` et `hibernate` dans `debug.txt` ne donne aucune ligne. La configuration n'apparaît donc ni dans `Positive matches`, ni dans `Negative matches`. Mon jar ne contient aucun jar JDBC dans `BOOT-INF/lib/`. Ma prédiction était fausse. Je suppose que Spring ne l'évalue même pas faute de module JDBC, mais je ne l'ai pas vérifié.

## Étape 12 — Jar

Prédiction : je pense que `spring-boot-devtools` n'est pas embarqué dans le jar.

Résultat :

- `BOOT-INF/lib/` contient **42 jars** ;
- aucun jar `devtools` dans cette liste, donc ma prédiction est juste ;
- taille du jar : **22 073 498 octets** (environ 21 Mio).

## Étape 13 — Manifeste

Extrait de `META-INF/MANIFEST.MF` :

```
Main-Class: org.springframework.boot.loader.launch.JarLauncher
Start-Class: org.sebsy.bestioles.BestiolesApplication
```

- `Main-Class` est la classe que `java -jar` lance. C'est `JarLauncher`, fourni par Spring Boot. Elle crée un classloader qui sait lire `BOOT-INF/classes/` et `BOOT-INF/lib/`.
- `Start-Class` est ma classe `BestiolesApplication`. `JarLauncher` la charge puis l'appelle, ce qui démarre Spring et le serveur Tomcat intégré.

J'ai supprimé le dossier `META-INF/` créé à la racine du projet.

## Étape 14 — Jar sans `--debug`

Je lance `java -jar target\bestioles-0.0.1-SNAPSHOT.jar --server.port=8081`, puis j'appelle `curl.exe "localhost:8081/hello?name=Lea"` :

```
HTTP/1.1 200
Content-Type: text/plain;charset=UTF-8
Content-Length: 14

Bonjour, Lea !
```

Ligne de démarrage :

```
2026-12-03T12:10:07.480+01:00  INFO 30908 --- [bestioles] [           main] o.sebsy.bestioles.BestiolesApplication   : Started BestiolesApplication in 4.18 seconds (process running for 4.916)
```

Comparaison : à l'étape 5, l'application démarrait sur le thread `restartedMain`. Ici elle démarre sur `main`. Avec `spring-boot:run`, DevTools est présent et redémarre l'application dans un nouveau thread. Dans le jar, DevTools n'est pas embarqué (étape 12) : il n'y a donc pas de redémarrage, et tout reste sur `main`. DevTools ne sert donc qu'en développement.

## Pièges rencontrés

Ce qui n'a pas marché pour moi, et ce que j'ai fait :

1. **Le port par défaut n'est pas 8081.** Avec `spring-boot:run` sans option, l'application écoute sur **8080** (étape 5). Pour le jar, je passe `--server.port=8081` comme demandé dans l'énoncé.
2. **Une classe principale mal placée casse `/hello` (étape 10).** Après avoir déplacé `BestiolesApplication` dans `org.sebsy.bestioles.app`, `/hello` répond `404 Not Found`. Le component scan ne couvre que le package de la classe principale et ses sous-packages. J'ai remis la classe à sa place, et `verify` repasse.
3. **DevTools ne recharge rien sans compilation (étape 9).** DevTools surveille `target/classes`. Il faut `.\mvnw.cmd -q compile` (ou *Build Project* dans l'IDE). Après la compilation, `Salut, Lea !` est apparu.
4. **`DataSourceAutoConfiguration` n'est pas dans le rapport (étape 11).** Ma prédiction (section `Negative matches`) était fausse, je l'ai corrigée ci-dessus.
5. **`debug.txt` doit être ignoré avant tout commit.** Sans la ligne dans `.gitignore`, le rapport de 681 lignes partirait dans Git. J'ai ajouté la ligne avant tout commit.
6. **Version de Spring Boot.** L'énoncé demande 4.1.2, mon projet est en 4.1.3. Je garde 4.1.3 (voir l'en-tête).

-- Notes repris et corrigé par copilot pour une meilleure relecture ;-)

## TP 03 — Configuration typée

### Socle

#### Étape 1 — Dépendance de validation

J'ajoute une dépendance, `spring-boot-starter-validation`, sans scope explicite : son scope est
donc `compile`. Le projet passe de cinq à six dépendances directes.

#### Étapes 2 à 4 — Propriétés du refuge

J'ai configuré `bestioles.refuge` dans `application.yaml` et créé `RefugeProperties`, un record
validé par Spring. `AffichageRefuge` affiche ses valeurs au démarrage.

**Prédiction :** je pense que le démarrage affichera `>>> Refuge des Bestioles : 30 places`.

Résultat obtenu :

```text
>>> Refuge des Bestioles : 30 places
```

#### Étape 5 — Capacité invalide

**Prédiction :** avec `capacite-max: 0`, je pense que la validation refusera le démarrage, car la
capacité doit être au moins égale à 1. La position indiquée devrait désigner la valeur `0` dans
`application.yaml`.

Résultat obtenu :

```text
APPLICATION FAILED TO START
***************************

Description:

Binding to target org.sebsy.bestioles.config.RefugeProperties failed:

    Property: bestioles.refuge.capaciteMax
    Value: "0"
    Origin: class path resource [application.yaml] - 8:19
    Reason: doit être supérieur ou égal à 1


Action:

Update your application's configuration
```

La position `8:19` correspond à la valeur `0` de `capacite-max` dans mon `application.yaml`.

#### Étape 6 — Valeur non numérique

**Prédiction :** avec `capacite-max: trente`, je pense que la conversion en entier échouera avant
la validation. Je comparerai la propriété signalée à celle du point 5.

Résultat obtenu :

```text
APPLICATION FAILED TO START
***************************

Description:

Failed to bind properties under 'bestioles.refuge.capacite-max' to int:

    Property: bestioles.refuge.capacite-max
    Value: "trente"
    Origin: class path resource [application.yaml] - 8:19
    Reason: failed to convert java.lang.String to @jakarta.validation.constraints.Min @jakarta.validation.constraints.Max int (caused by java.lang.NumberFormatException: For input string: "trente")


Action:

Update your application's configuration
```

Au point 5, `Property` affiche le nom du composant Java `capaciteMax` et l'erreur est la
validation de la borne minimale. Ici, `Property` reprend la clé YAML `capacite-max` et l'échec
est une conversion du texte `trente` en entier.

#### Étape 7 — Profil `dev`

Le bloc `management` est déplacé dans `application-dev.yaml`, pour que l'endpoint Actuator
`beans` ne soit exposé que dans le profil de développement.

#### Étapes 12 et 13 — Priorité des sources

**Prédictions écrites avant les lancements :**

| # | Lancement | Prédiction | Obtenu |
| - | --------- | ---------- | ------ |
| 1 | Jar, profil par défaut | `>>> Refuge des Bestioles : 30 places` | `>>> Refuge des Bestioles : 30 places` |
| 2 | Jar, profil `dev` | `>>> Refuge (dev) : 5 places` | `>>> Refuge (dev) : 5 places` |
| 3 | `dev` et variable `BESTIOLES_REFUGE_CAPACITEMAX=12` | `>>> Refuge (dev) : 12 places` | `>>> Refuge (dev) : 12 places` |
| 4 | `dev` et argument `--bestioles.refuge.capacite-max=7` | `>>> Refuge (dev) : 7 places` | `>>> Refuge (dev) : 7 places` |
| 5 | `dev`, variable à 12 et argument à 7 | `>>> Refuge (dev) : 7 places` | `>>> Refuge (dev) : 7 places` |

**Prédiction sur l'ordre :** je pense que, pour une même propriété, l'argument de ligne de
commande l'emportera sur la variable d'environnement, qui l'emportera sur le fichier du profil,
puis sur le fichier de configuration commun.

Les cinq valeurs obtenues confirment cette prédiction : argument de ligne de commande,
variable d'environnement, fichier `application-dev.yaml`, puis fichier `application.yaml`.

### Approfondissement

Résultats des points 8 à 11 et 15 à consigner après leur réalisation.

#### Étape 8 — Notifier console en `dev`

**Prédiction :** je pense qu'en `dev`, `adoptionService` dépendra de `emailNotifier` et `clock`,
`rappelService` de `smsNotifier`, et `alerteService` de `emailNotifier`, `smsNotifier` et
`consoleNotifier`.

Les dépendances retournées par `BeansEndpoint` pendant le contexte `dev` sont :

```text
adoptionService : emailNotifier, clock
rappelService : smsNotifier
alerteService : emailNotifier, smsNotifier, consoleNotifier
```

#### Étape 9 — Aucun e-mail en `dev`

**Prédiction :** je pense que `emailNotifier` sera absent en `dev`. `adoptionService` utilisera
`consoleNotifier` comme notifier par défaut, `rappelService` conservera `smsNotifier`, et
`alerteService` recevra `smsNotifier` et `consoleNotifier`. Sans profil actif, l'e-mail restera
disponible et prioritaire.

Le test des contextes confirme les dépendances suivantes :

```text
dev :
adoptionService : consoleNotifier, clock
rappelService : smsNotifier
alerteService : consoleNotifier, smsNotifier

profil par défaut :
adoptionService : emailNotifier, clock
rappelService : smsNotifier
alerteService : emailNotifier, smsNotifier
```

#### Étape 10 — Adresse de contact dans l'e-mail

**Prédiction :** je pense que `emailNotifier` dépendra du bean de propriétés
`bestioles.refuge-org.sebsy.bestioles.config.RefugeProperties`.

Le contexte confirme que `emailNotifier` dépend de
`bestioles.refuge-org.sebsy.bestioles.config.RefugeProperties`.

#### Étape 11 — Profil `prod`

**Prédiction :** sans `BESTIOLES_CONTACT_EMAIL`, je pense que le démarrage échouera faute de
valeur pour `bestioles.refuge.email-contact`. Avec la variable définie, je pense que la ligne
affichera les propriétés communes et que `/actuator/beans` répondra 404.

Le test du contexte `prod`, avec `BESTIOLES_CONTACT_EMAIL=accueil@refuge-bestioles.fr`, démarre et
lit cette adresse. `application-prod.yaml` ne déclare pas d'exposition Actuator supplémentaire.
La ligne obtenue est :

```text
>>> Refuge des Bestioles : 30 places
```

Sans variable, le bloc d'échec est :

```text
APPLICATION FAILED TO START
***************************

Description:

Binding to target org.sebsy.bestioles.config.RefugeProperties failed:

    Property: bestioles.refuge.emailContact
    Value: "${BESTIOLES_CONTACT_EMAIL}"
    Origin: class path resource [application-prod.yaml] - 3:20
    Reason: doit être une adresse électronique syntaxiquement correcte


Action:

Update your application's configuration
```

La propriété pointe vers le champ `emailContact`; la variable manquante laisse le placeholder
littéral, qui échoue à la validation `@Email`. Le test HTTP confirme aussi que `/actuator/beans`
répond 404 en `prod`.

#### Étape 15 — Profil activé par variable

**Prédiction :** avec `SPRING_PROFILES_ACTIVE=dev` et sans argument de profil, je pense que la
ligne sera `>>> Refuge (dev) : 5 places`. Le contexte `dev` avec profil activé par les tests affiche
bien, avec cette variable d'environnement :

```text
>>> Refuge (dev) : 5 places
```

Ce lancement ajoute que la variable d'environnement peut activer le profil `dev`, en plus de
l'argument de ligne de commande.

#### Étape 14 — Vérification de l'absence de base de données

`git grep -n datasource` ne trouve pas de configuration de base de données ; son seul résultat
est une mention historique dans ces notes. Une recherche limitée à `src` ne doit rien retourner.

## TP 06 — Projections & pagination

### Socle

#### Prédictions (écrites avant le lancement)

Je pense que `Page` émet un `COUNT` seulement quand il est nécessaire : Spring Data ne le lance pas
si l'offset est 0 et que le contenu tient dans une seule page. Pour `Slice`, je pense qu'il n'y a
jamais de `COUNT` : la requête ramène une ligne de plus que la taille de page, pour savoir s'il y a
une page suivante.

| # | Appel | Requêtes prédites | Résultat prédit |
| - | ----- | ----------------- | --------------- |
| 1 | `findByAgeLessThan(40)`, page 0, 2 par page, tri `firstname` | 2 (contenu + `COUNT`, car 2 lignes = taille de page) | `[Karim, Lea]`, 2 pages, 3 au total |
| 2 | `findByAgeLessThan(60)`, page 0, 10 par page | 1 (pas de `COUNT`, 4 < 10) | `[Henri, Karim, Lea, Sofia]`, 1 page, 4 au total |
| 3 | `findAll(page 1, 2 par page, tri `name`)` | 2 (offset 2, donc `COUNT`) | `[Nala, Oscar]`, 4 pages, 7 au total |
| 4 | `findBySpeciesCommonName("Chat")`, page 0, 2 par page (`Slice`) | 1 (taille + 1 = 3 lignes, pas de `COUNT`) | `[Mia, Nala]`, `hasNext` = true |

Je prévois donc 6 lignes `Hibernate:` au total : 2, 1, 2, 1.

Résultats relevés :

| # | Requêtes relevées | Résultat relevé |
| - | ----------------- | --------------- |
| 1 | 2 (contenu + `COUNT`) | `[Karim Benali, Lea Martin]`, 2 pages, 3 au total |
| 2 | 1 (pas de `COUNT`) | `[Henri Lamarque, Karim Benali, Lea Martin, Sofia Rossi]`, 1 page, 4 au total |
| 3 | 2 (contenu + `COUNT`) | `[Nala, Oscar]`, 4 pages, 7 au total |
| 4 | 1 (taille + 1 lignes, pas de `COUNT`) | `[Mia, Nala]`, `hasNext` = true |

Les 4 appels donnent les requêtes prédites : 6 lignes `Hibernate:` au total (2, 1, 2, 1). Les résultats
sont aussi ceux prédits.

Les `Hibernate:` sont affichés une fois par requête dans la console ; les lignes `DEBUG` de
`org.hibernate.SQL` les dupliquent, je ne les compte pas.

Dans la sortie PowerShell, `é` et `·` s'affichent mal : c'est l'encodage de la console Windows. Les
sources et `NOTES.md` sont en UTF-8, le code n'est pas en cause.

#### Étape 5 — Valeurs liées au `LIMIT`

Relancé avec `--logging.level.org.hibernate.orm.jdbc.bind=TRACE` :

| # | Requête | Valeurs liées |
| - | ------- | ------------- |
| 1 | contenu | `age < 40`, `limit 2` |
| 1 | `COUNT` | `age < 40` (pas de `limit`) |
| 2 | contenu | `age < 60`, `limit 10` |
| 3 | contenu | `limit ?,?` : offset 2, taille 2 |
| 3 | `COUNT` | aucune valeur liée |
| 4 | contenu | `common_name = 'Chat'`, `limit 3` |

Le `Page` lie la taille de page (2 ou 10), et l'offset quand il y en a un (2 à l'étape 3, qui est
écrit `limit ?,?` : offset puis taille en MariaDB). Le `Slice` lie 3 : taille (2) + 1. C'est cette
ligne en trop qui permet de savoir s'il existe une page suivante, sans `COUNT`.