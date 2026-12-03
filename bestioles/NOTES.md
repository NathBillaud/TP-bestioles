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