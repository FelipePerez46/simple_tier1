# Simple Tiers (NeoForge 1.21.1)

Ferramentas, armas e armaduras ganham uma categoria de qualidade, de Super Poop (-25%) a Ultimate (+25%).
Dano, velocidade de ataque, armadura, resistência, velocidade de mineração e durabilidade sobem ou descem juntos.

## Tier Upgrade Table
Receita: Smithing Table no centro, 8 lingotes de ouro em volta.
Coloque o item, o material base (ex.: diamante para espada de diamante), ametista, lápis-lazúli e redstone.
Sobe 1 categoria, sempre com sucesso, até Ultimate.

## Gerar o .jar no GitHub
1. Suba esta pasta para um repositório.
2. Aba **Actions** > workflow **Build**: o .jar fica em **Artifacts** (`simple-tiers-jar`).
3. Para publicar em Releases: crie uma tag `v0.1.0` (o workflow **Release** anexa o .jar).

## Localmente
`gradle build` (Gradle 8.10+, Java 21). O .jar sai em `build/libs/`.
