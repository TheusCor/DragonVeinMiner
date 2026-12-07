# Dragon VeinMiner 0.1.0 (alpha)

Projeto de mod exclusivamente para o cliente Minecraft 1.7.10 / Forge, Java 8. Codigo original experimental. Nao instalar no servidor. Nao inclui arquivos do Minecraft, Forge ou DBC.

## Compilar pelo GitHub
1. Crie um repositorio vazio separado do DragonLauncher-iOS (pode ser privado, sujeito aos limites de Actions da conta).
2. Extraia o ZIP. Envie o conteudo da pasta DragonVeinMiner-v0.1-source para a raiz do repositorio, inclusive a pasta oculta `.github`.
3. Actions > Build Dragon VeinMiner > Run workflow > main.
4. Se a compilacao terminar com sucesso, baixe o artefato, extraia o JAR e coloque-o na pasta mods da instancia Forge 1.7.10. Nao use o ZIP de fontes como mod.

Alternativa local: JDK 21 para Gradle 8.14.3, JDK 8 para a toolchain, acesso a internet e `gradle build`. O plugin RetroFuturaGradle configura o ambiente legado e reobfuscacao. O JAR esperado fica em build/libs.

## Como usar (apos compilar e testar)
- Equipe uma picareta, entre em primeira pessoa, mire em um bloco de minerio e pressione F10. Configure outra tecla em Opcoes > Controles se houver conflito. No Amethyst, adicione um botao correspondente ao atalho.
- O mod tenta minerar ate 32 blocos adjacentes por face, do mesmo bloco e metadata. Reconhecimento experimental via nome do bloco ou Ore Dictionary (inclui nome Warenai). Nao ha uma lista DBC validada.
- A mira muda automaticamente. So tenta minerar blocos visiveis, dentro do alcance normal, um de cada vez. Nao acelera a picareta nem altera o servidor. Nao garante minerar uma veia inteira se parte dela estiver fora de alcance ou oculta.
- F10 cancela. Abrir menu, trocar ferramenta/slot, clicar manualmente, sair do mundo, modo terceira pessoa ou timeout de 30 s interrompem. Evite mover a mira durante o ciclo.
- Use somente em mundos ou servidores onde o administrador autoriza automacao de mineracao. O servidor continua decidindo quais blocos quebram.

## Estado e testes
Codigo-fonte e workflow preparados, ainda sem compilacao real por falta de acesso as dependencias externas no ambiente de criacao. Nao testado em Forge, DBC nem Amethyst. A primeira compilacao pode exigir ajustes de mapeamentos ou dependencias. Teste primeiro em mundo local com minerio de ferro, cancelamento, durabilidade, alcance e depois Warenai. Em seguida, teste com autorizacao no servidor. Nao instale builds que apresentem falhas.

Referencias tecnicas: https://github.com/GTNewHorizons/RetroFuturaGradle ; https://makamys.github.io/MCJavadoc/forge-1.7.10-10.13.4.1614/
