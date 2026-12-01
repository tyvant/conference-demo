# Générateur Euromillions anti-popularité

> **À lire d'abord.** Une grille générée ici a exactement la même probabilité de gagner que n'importe
> quelle autre (1 sur 139 838 160 pour le jackpot). Le générateur vise seulement à réduire le nombre
> de co-gagnants, donc le partage du gain, en cas de victoire. L'espérance de gain reste négative.

## Principe

1. Tirage d'une grille **uniforme** (5 numéros parmi 1-50, 2 étoiles parmi 1-12).
2. Rejet si son **score de popularité** dépasse le seuil, ou si c'est une **ancienne combinaison
   gagnante** (2 002 tirages FDJ, du 13/02/2004 au 27/11/2026).
3. Les grilles acceptées restent uniformes parmi les grilles admissibles.

Le score est une somme pondérée, en échelle log (un poids `w` multiplie les co-gagnants attendus
par `exp(w)`). Les poids viennent de la régression de la phase 1 (rang 4+2, historiques FDJ
2016-2026, effets répliqués hors échantillon sur 2023-2026) :

| Caractéristique | Poids |
|---|---|
| Chaque numéro ≤ 31 | +0,113 |
| Présence du 7 | +0,094 |
| Présence du 13 | +0,057 |
| Chaque paire de numéros consécutifs | −0,090 |
| Somme des numéros (par 10) | −0,024 |
| Chaque multiple de 5 | −0,031 |
| Chaque étoile 10, 11 ou 12 | −0,255 |
| Étoile 7 | +0,125 |
| Étoiles consécutives | −0,146 |

Limite connue : les poids sont mesurés sur les petits rangs (2 à 4 numéros trouvés). L'effet sur
le jackpot est extrapolé, pas mesuré.

## Paramètres (`application.yml`)

| Propriété | Défaut | Rôle |
|---|---|---|
| `generator.max-quantile` | `0.10` | Ne garder que les 10 % de grilles les moins populaires |
| `generator.max-score` | – | Seuil de score explicite, prioritaire sur le quantile |
| `generator.exclude-past-winners` | `true` | Exclure les anciennes combinaisons gagnantes |
| `generator.calibration-samples` | `200000` | Grilles tirées au démarrage pour calibrer le seuil |
| `popularity.weights.*` | voir ci-dessus | Poids du score |

Avec le seuil par défaut, une grille acceptée a en moyenne environ 0,6 à 0,7 fois le nombre de
co-gagnants d'une grille moyenne (estimation).

## Utilisation

```bash
mvn test
mvn spring-boot:run
curl 'http://localhost:8080/api/grids?count=5'
```

Réponse : pour chaque grille, `score`, `coWinnersMultiplier` (co-gagnants attendus relatifs à une
grille moyenne) et `popularityRank` (part des grilles au moins aussi peu populaires), plus le seuil
et l'avertissement.

## Déploiement (Docker)

L'image se construit depuis ce dossier ; les tests Maven tournent pendant le build.

```bash
docker build -t euromillions-generator .
docker run -d --restart unless-stopped -p 8080:8080 euromillions-generator
curl 'http://localhost:8080/api/grids?count=5'
```

- Le port d'écoute suit la variable `PORT` (8080 par défaut), comme l'attendent la plupart des PaaS.
- Empreinte mesurée : environ 190 Mo de RAM après démarrage ; une instance à 512 Mo suffit.
- Les paramètres se surchargent par variables d'environnement Spring, par exemple
  `GENERATOR_MAX_QUANTILE=0.05`. Aucun secret n'est nécessaire.

### Render

Le fichier `render.yaml` à la racine du dépôt décrit le service (offre gratuite, Francfort).
Une fois ce fichier sur `master`, ouvrir
<https://render.com/deploy?repo=https://github.com/tyvant/conference-demo>, se connecter et valider.
Render reconstruit l'image à chaque push touchant `euromillions-generator/`. Sur l'offre gratuite,
le service s'endort après 15 minutes sans trafic : la première requête suivante prend environ une minute.
