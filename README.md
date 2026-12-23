# KOHLER CHESS AI

Assistente Android de análise de xadrez para uso em treinamento e partidas contra bots.

## O que esta versão implementa
- Captura autorizada da tela Android usando MediaProjection.
- Detecção automática do tabuleiro 8×8 em capturas de tela.
- Calibração visual das peças a partir da posição inicial e do tema de tabuleiro escolhido.
- Acompanhamento das alterações do tabuleiro.
- Stockfish 18 nativo para calcular até três candidatas.
- Painel flutuante com setas sobre o tabuleiro.
- Narração da melhor jogada em português do Brasil usando o TTS instalado no Android.
- Não toca na tela do Chess.com nem move peças automaticamente.

## Como usar
1. Abra KOHLER CHESS AI e selecione se está jogando com as peças brancas ou pretas.
2. Permita a janela flutuante nas configurações do Android.
3. Toque em Começar a observar e aceite a autorização oficial de captura de tela.
4. O app vai para segundo plano e mostra o painel flutuante.
5. Abra uma partida nova no Chess.com e mantenha o tabuleiro na posição inicial até aparecer “Calibrated”.
6. Jogue normalmente. As sugestões aparecem na sua vez.

A calibração inicial é necessária porque o app aprende as peças do tema visual que está sendo usado. Se mudar o tema ou virar o tabuleiro, toque em Recalibrar.

## Precisão e limitações
A classificação visual usa amostras de pixels e comparação com os modelos aprendidos na posição inicial; ela pode confundir peças visualmente parecidas. Se o painel indicar posição incerta, pause e recalibre. O sistema ainda não reconstrói direitos de roque nem captura en passant com histórico completo. A voz utiliza o mecanismo TTS e as vozes disponíveis no aparelho; a seleção de voz feminina depende das vozes instaladas.

Use o assistente em treino, contra bots ou análise própria, e não para obter ajuda externa em partidas ranqueadas contra pessoas.

## Build
O GitHub Actions baixa o binário oficial Stockfish 18 para Android arm64, verifica SHA-256 e compila o APK debug. O arquivo aparece como artefato `kohler-chess-ai-arm64-debug` numa execução concluída com sucesso.

## Atribuição e licenças
Os módulos de captura de tela, detecção de tabuleiro, classificação inicial, painel flutuante e análise de jogadas foram adaptados do projeto [OpenCheps](https://github.com/Sethdsai/opencheps), de Sethdsai, sob licença MIT. O motor Stockfish é distribuído sob GPL-3.0; consulte https://github.com/official-stockfish/Stockfish.
