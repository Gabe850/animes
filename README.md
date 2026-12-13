# Animes

App Android de catálogo de animes. Os dados vêm da API gratuita do AniList.

## Estrutura

```
app/   telas (Activity, Fragments, Adapters, layouts)
core/  dados (API do AniList, modelos, repositório)
```

A tela nunca fala direto com a API: `HomeFragment` → `HomeViewModel` → `AnimeRepository` → `AniListApi`.

## Enviar para o GitHub pelo Termux

```sh
pkg install git gh unzip
unzip Animes.zip -d ~ && cd ~/Animes
git init -b main
git add .
git commit -m "Primeira versão"
gh repo create animes --private --source=. --push
```

## Baixar o APK

No GitHub: repositório → aba **Actions** → último "Build APK" → em **Artifacts**, baixe `animes-debug`.
O APK vem dentro de um .zip.
