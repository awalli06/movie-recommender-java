# Movie Recommendation System

A Java command-line movie recommender using genre preferences, user ratings, and popularity-based cold-start recommendations.

## Features

- Content-based genre recommendations
- Popularity fallback for new users
- Rating updates and rated-movie exclusion
- File parsing and error logging
- Separate catalog, rating manager, algorithm, and CLI classes

## Run locally

Requires Java 17+.

```sh
mkdir -p bin
javac -d bin src/*.java
cd src
java -cp ../bin App
```

Commands include `listMovies`, `updateRating 3 5`, `recommend 5`, `help`, and `exit`. Start from `src` so the original relative data paths resolve correctly.

## Status and limitations

Updating ratings affects the session but does not write them back to disk. Input records must follow the expected CSV-like format. The supplied movie dataset is retained; personal session ratings and generated logs are excluded.

## Credits

Collaborative COMPSCI 2ME3 project by Alhan Walli and teammates. Original Git authors include AdamMeddah and swagbit1. Source comments are preserved; this portfolio copy does not claim sole authorship.
