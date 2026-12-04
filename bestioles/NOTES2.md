# Notes — TP 02 Injection & conflits

## Étape 1 — Notifier par e-mail

J'ai créé l'interface `Notifier` avec une méthode `send` qui reçoit un destinataire et un message.
J'ai ensuite créé `EmailNotifier`, qui utilise cette interface. Avec `@Component`, Spring peut
créer et gérer un objet de cette classe.

Pour l'instant, aucun e-mail n'est envoyé : la méthode écrit seulement le destinataire et le
message dans les logs.

## Étape 2 — Service d'adoption

J'ai créé `AdoptionService`. Son constructeur reçoit un `Notifier` pour envoyer le message et une
`Clock` pour connaître la date. Je les garde dans des champs `final`, car ils ne changent pas après
la création du service.

La méthode `adopter` utilise l'horloge pour obtenir la date, écrit le message au format
`jj/mm/aaaa` et renvoie la date de l'adoption.

## Étape 3 — Démarrage sans horloge

Ma prédiction : je pense que l'application ne va pas démarrer, car Spring doit fournir une `Clock`
au constructeur de `AdoptionService` et je n'ai pas encore déclaré de bean pour cette horloge.

La tentative de lancement s'est arrêtée à l'étape de construction Maven. Dans le terminal, la
commande `mvn compile` indique que `mvn` n'est pas reconnu. Sous Windows, je peux utiliser le
Maven Wrapper du projet avec `.\mvnw.cmd` à la place.

J'ai ensuite lancé `.\mvnw.cmd spring-boot:run` et obtenu :

```text
APPLICATION FAILED TO START
***************************

Description:

Parameter 1 of constructor in org.sebsy.bestioles.service.AdoptionService required a bean of type 'java.time.Clock' that could not be found.


Action:

Consider defining a bean of type 'java.time.Clock' in your configuration.

[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  7.082 s
[INFO] Finished at: 2026-12-03T12:30:23+01:00
[INFO] ------------------------------------------------------------------------
```

Ma prédiction était juste : Spring ne trouve pas de bean `Clock`, donc l'application ne démarre
pas. Le paramètre 1 est le deuxième paramètre du constructeur : la numérotation commence à 0.
Il correspond à `clock`. Même si Maven affiche `BUILD SUCCESS`, le message indique bien que
l'application n'a pas démarré.

## Étape 4 — Configuration de l'horloge

J'ai créé `HorlogeConfig` avec une méthode annotée `@Bean`. Elle fournit à Spring une `Clock`
réglée sur le fuseau `Europe/Paris`, que le service d'adoption peut recevoir.

J'ai vérifié avec `.\mvnw.cmd verify` : le test du contexte passe et Maven affiche
`BUILD SUCCESS`. Une application Bestioles répond aussi sur le port 8081.

## Étape 6 — Voir les beans

J'ai ajouté `health,beans` dans `application.yaml` pour exposer les deux endpoints Actuator.
L'endpoint `/actuator/beans` permet de voir les beans créés et leurs dépendances.

Résultat relevé pour `adoptionService` :

```json
{
    "type":  "org.sebsy.bestioles.service.AdoptionService",
    "dependencies":  [
                         "emailNotifier",
                         "clock"
                     ]
}
```

Résultat relevé pour `clock` :

```json
{
    "type":  "java.time.Clock$SystemClock",
    "dependencies":  [
                         "horlogeConfig"
                     ]
}
```

Je vois que `adoptionService` dépend bien de `emailNotifier` et de `clock`. Le bean `clock`
dépend de `horlogeConfig`, car c'est cette classe de configuration qui le crée.

J'ai aussi rencontré un piège : un nouveau lancement a échoué parce que le port 8081 était déjà
utilisé. Il y avait déjà une application Bestioles qui répondait sur ce port.

## Étape 7 — Deux notifiers

J'ai ajouté `SmsNotifier`, qui implémente aussi `Notifier` et écrit les SMS dans les logs sans
réellement les envoyer. Après redémarrage, j'ai obtenu :

```text
***************************
APPLICATION FAILED TO START
***************************

Description:

Parameter 0 of constructor in org.sebsy.bestioles.service.AdoptionService required a single bean, but 2 were found:
        - emailNotifier: defined in file [D:\workspace\TP JAVA\bestioles\target\classes\org\sebsy\bestioles\notif\EmailNotifier.class]
        - smsNotifier: defined in file [D:\workspace\TP JAVA\bestioles\target\classes\org\sebsy\bestioles\notif\SmsNotifier.class]

This may be due to missing parameter name information

Action:

Consider marking one of the beans as @Primary, updating the consumer to accept multiple beans, or using @Qualifier to identify the bean that should be consumed

Ensure that your compiler is configured to use the '-parameters' flag.
You may need to update both your build tool settings as well as your IDE.
(See https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-6.1-Release-Notes#parameter-name-retention)
```

Le constructeur demande un seul `Notifier`, mais Spring trouve `emailNotifier` et `smsNotifier`.
Il ne sait pas lequel choisir. Le message ajoute aussi une piste sur les noms des paramètres et
l'option de compilation `-parameters` ; je ne l'ai pas vérifiée ici.

## Étape 10 — Choisir le notifier par défaut

J'ai ajouté `@Primary` sur `EmailNotifier` : Spring le choisira par défaut quand un service
demande un seul `Notifier` sans préciser lequel.

## Étape 11 — Dépendances d'`adoptionService`

Ma prédiction : je pense que ses dépendances seront `emailNotifier` et `clock`, car l'e-mail est
maintenant le notifier par défaut et le service utilise toujours l'horloge.

## Étape 13 — Vérification

J'ai lancé `.\mvnw.cmd verify` après l'ajout de `@Primary` :

```text
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Le commit reste à faire.

## Approfondissement

Plus tard, je pourrai tester le service sans Spring, explorer d'autres solutions au conflit et
créer puis résoudre une dépendance circulaire.

## Étape 14 — Dépendance circulaire

**Prédiction :** je pense que l'application ne démarrera pas. `Chenil` demande un `Soigneur` dans
son constructeur, tandis que `Soigneur` demande un `Chenil` dans le sien ; Spring ne peut donc pas
construire le premier bean sans construire l'autre.

Résultat obtenu :

```text
APPLICATION FAILED TO START
***************************

Description:

The dependencies of some of the beans in the application context form a cycle:

┌─────┐
|  chenil defined in file [D:\workspace\TP JAVA\bestioles\target\classes\org\sebsy\bestioles\cycle\Chenil.class]
↑     ↓
|  soigneur defined in file [D:\workspace\TP JAVA\bestioles\target\classes\org\sebsy\bestioles\cycle\Soigneur.class]
└─────┘


Action:

Relying upon circular references is discouraged and they are prohibited by default. Update your application to remove the dependency cycle between beans. As a last resort, it may be possible to break the cycle automatically by setting spring.main.allow-circular-references to true.
```

Le lancement confirme ma prédiction. Le contexte Spring échoue, même si Maven termine avec
`BUILD SUCCESS` : le goal `spring-boot:run` s'est exécuté, mais l'application n'a pas démarré.




 JE PEUX ARRETER LES NOTES......... 

 repris et rangé par copilot