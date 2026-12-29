name: Build mod
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v5
      - name: Susun folder
        run: |
          mkdir -p src/main/java/id/tierdisplay/mixin src/main/resources
          mv TierDisplay.java TierConfig.java TierFormat.java src/main/java/id/tierdisplay/
          mv PlayerMixin.java PlayerTabOverlayMixin.java src/main/java/id/tierdisplay/mixin/
          mv fabric.mod.json tierdisplay.mixins.json src/main/resources/
      - uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: 25
      - uses: gradle/actions/setup-gradle@v5
        with:
          gradle-version: 9.5.1
      - run: gradle build --stacktrace
      - uses: actions/upload-artifact@v5
        with:
          name: tierdisplay-jar
          path: build/libs/*.jar
