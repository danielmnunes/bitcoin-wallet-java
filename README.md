# Wallet Bitcoin (CLI)

Carteira HD de Bitcoin **Testnet** em Java 25, usando [bitcoinj](https://bitcoinj.org/) 0.17.1.

## Pré-requisitos

- JDK 25+
- Gradle (só para gerar o wrapper na primeira vez; depois use `./gradlew`)

## Comandos

```bash
./gradlew run --args="create"
./gradlew run --args="address"
./gradlew run --args="sync"
./gradlew run --args="balance"
./gradlew run --args="send tb1q... 0.001"
./gradlew run --args="info"
./gradlew run --args="restore --mnemonic \"word1 word2 ... word12\""
./gradlew run --args="--help"
```

No Windows (PowerShell):

```powershell
.\gradlew.bat run --args="create"
.\gradlew.bat run --args="address"
```

## Fluxo rápido

1. `create` — gera seed BIP39 e endereço `tb1...` (SegWit P2WPKH)
2. Anote o mnemônico offline
3. Peça coins em um [faucet Testnet](https://coinfaucet.eu/en/btc-testnet/)
4. `sync` — baixa a chain SPV
5. `balance` / `send` — consultar e enviar

## Dados locais

Arquivos em `./wallet-data/` (`testnet.wallet`, `testnet.spvchain`). Já estão no `.gitignore`.

## Avisos

- Somente **Testnet** — sem mainnet nesta versão
- Seed em claro no arquivo `.wallet` (adequado para experimentos)
- Perder o mnemônico = perder os fundos de teste
