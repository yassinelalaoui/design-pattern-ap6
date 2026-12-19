# Design Patterns — AP6

Application Java de gestion d’un conteneur d’agents et de leurs transactions. Le projet illustre les motifs demandés dans l’énoncé et utilise AspectJ pour les traitements transversaux.

## Organisation

- `model` contient les agents, les transactions construites par le builder et le conteneur unique.
- `observer` et `strategy` gèrent les abonnements et le traitement des notifications. Une vente augmente le score et un achat le diminue.
- `display` définit le contrat HDMI et l’adaptateur d’un moniteur VGA.
- `aspect` regroupe les annotations et les aspects de journalisation, de cache et d’autorisation.
- `prototype` propose la copie de paramètres réutilisables. Les transactions finales passent toujours par le builder.

## Compilation et démonstration

Un JDK compatible avec Java 8 ou supérieur et Maven sont nécessaires. Le tissage AspectJ est effectué pendant la compilation.

```powershell
mvn clean test
$aspectj = "$env:USERPROFILE\.m2\repository\org\aspectj\aspectjrt\1.9.6\aspectjrt-1.9.6.jar"
java -cp "target/classes;$aspectj" ma.glsid.ap6.Application
```

Pour un cache Maven placé ailleurs, adaptez le chemin du JAR à ce cache et passez `-Dmaven.repo.local=CHEMIN` à Maven. Les tests JUnit couvrent les transactions, les abonnements, le conteneur, l’adaptateur et les aspects.

## Comptes de démonstration

Le compte `admin` avec le mot de passe `admin123` possède les rôles ADMIN et USER. Le compte `analyst` avec le mot de passe `analyst123` possède le rôle USER et peut consulter les données. Les identifiants sont intégrés pour cette démonstration locale.

Le cache de la transaction maximale est lié à la révision de l’agent. L’ajout d’une transaction change cette révision et provoque un nouveau calcul. Le contrôle d’accès intervient avant la lecture du cache.
