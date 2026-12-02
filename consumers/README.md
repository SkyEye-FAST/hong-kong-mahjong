# Published-library consumers

Run from the library root.

```sh
./gradlew publishToMavenLocal verifyPublication --warning-mode fail
./gradlew -p consumers clean verify --warning-mode fail
```

The Java and Kotlin projects resolve
`top.skyeyefast:hong-kong-mahjong:0.1.0` from Maven Local. The Java project
uses the Maven POM and the Kotlin project uses Gradle module metadata. Both
compile and run on Java 17. The smoke tests exercise the public hand,
analysis, discard, decomposition, and scoring APIs with regular and
irregular examples.
