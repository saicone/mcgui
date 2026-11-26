<h1 align="center">mcgui</h1>

<h4 align="center">Powerful GUI system for Bukkit-based projects.</h4>

<p align="center">
    <a href="https://saic.one/discord">
        <img src="https://img.shields.io/discord/974288218839191612.svg?style=flat-square&label=discord&logo=discord&logoColor=white&color=7289da"/>
    </a>
    <a href="https://www.codefactor.io/repository/github/saicone/mcgui">
        <img src="https://www.codefactor.io/repository/github/saicone/mcgui/badge?style=flat-square"/>
    </a>
    <a href="https://docs.saicone.com/mcgui/">
        <img src="https://img.shields.io/badge/Saicone-mcgui%20Wiki-3b3bb0?logo=github&logoColor=white&style=flat-square"/>
    </a>
    <a href="https://javadoc.saicone.com/mcgui/">
        <img src="https://img.shields.io/badge/JavaDoc-Online-green?style=flat-square"/>
    </a>
    <a href="https://central.sonatype.com/artifact/com.saicone/mcgui">
        <img src="https://img.shields.io/maven-central/v/com.saicone/mcgui-api"/>
    </a>
</p>

Feature extensive API to create custom GUIs for Bukkit-based projects.

Usage of Bukkit API and Paper API for inventories, no packets involved.

Usage of Adventure API for text-related features.

## Dependency

How to implement mcgui dependency in your project.

This dependency contains the following artifacts:
* `mcgui-api` - API ready-to-use for your project, contains all the necessary classes to create GUIs.
* `mcgui-text-input-chat` - Module to process `TextInput.CHAT` and `TextInput.RAW_CHAT`.

build.gradle
```groovy
repositories {
    maven { url = uri('https://central.sonatype.com/repository/maven-snapshots') }
}

dependencies {
    implementation 'com.saicone:mcgui-api:1.0-SNAPSHOT'
}
```

build.gradle.kts
```kotlin
repositories {
    maven("https://central.sonatype.com/repository/maven-snapshots")
}

dependencies {
    implementation("com.saicone:mcgui-api:1.0-SNAPSHOT")
}
```

pom.xml
```xml
<dependencies>
    <dependency>
        <groupId>com.saicone</groupId>
        <artifactId>mcgui-api</artifactId>
        <version>1.0-SNAPSHOT</version>
        <scope>compile</scope>
    </dependency>
</dependencies>
```

> [!IMPORTANT]  
> Don't forget to [shade](https://gradleup.com/shadow/) the package `com.saicone.mcgui`.

## Sample

## Features

* can be used with gui builder or class implementation
* simple gui using slots
* layout gui (ideal for multiple filler items)
* paginated gui
* independent pages support
* custom scrolling support
* gui read/write access (ideal for guis that can accept input items from players)
* gui session metadata
* title computation based on metadata (ideal for textured guis using glyphs)
* global actions
* per slot actions
* built-in text input support (compatible with plugins that parse emojis in chat)
