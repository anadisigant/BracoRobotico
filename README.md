# Sistema de Manipulação de Braço Robótico Articulado
IFBA — Sistemas de Informação — Interface Homem-Máquina — 2026.2

Implementação Java/Swing do minimundo da Etapa 1. O projeto de monitor fornecido é referência técnica para protocolo e comunicação serial, não para o domínio ou a interface. A aplicação representa um braço virtual articulado em projeção isométrica. O firmware fornecido transmite dados, mas não recebe comandos de atuadores. Não há movimento físico, nem retorno de posição física; os valores comandados são do modelo virtual.

## Executar no Windows / NetBeans
1. Extraia o ZIP. Instale JDK 17 ou 21. Execute `iniciar.bat` ou `java -jar dist/braco-robotico-ihm-1.0.0.jar`.
2. Para editar: NetBeans > Arquivo > Abrir projeto > selecione a pasta com `pom.xml`. Limpar e Construir; Executar Projeto. Classe principal `br.com.mpu6050.App`. Maven baixa jSerialComm 2.11.4 na primeira construção. `mvn clean package` gera `target/braco-robotico-ihm-1.0.0.jar`.
3. Sem hardware: marque Demonstração, Conectar, Calibrar sensor, mantenha os controles X/Y imóveis por dois segundos. Selecione Base ou Haste, Ativar controle e arraste o simulador de inclinação. Parar suspende o controle; Reconhecer parada permite preparar uma nova ação.
4. Com Arduino: abra `firmware/mpu6050/mpu6050.ino` no Arduino IDE e carregue o firmware original se necessário. Selecione a placa e porta corretas. Feche o Monitor Serial, conecte na aplicação, aguarde ANG válido e calibre. Não conecte motores a este circuito.

## Ligações do sensor
O documento especifica Nano, enquanto a imagem de referência mostra Uno. No Nano clássico e Uno R3 com ATmega328P: SDA → A4, SCL → A5, GND → GND; VCC conforme especificação do módulo (5 V somente se o breakout aceitar). Não alimente um MPU6050 nu com 5 V. AD0 define 0x68/0x69; o firmware detecta ambos. A imagem original está em documentos/.

## Fluxo das etapas
- Etapa 2: selecione antes de conectar; somente base ativa, haste fixa em 30°. Etapa 3: base e haste disponíveis. Eixo 3 (pá) e garra ficam indisponíveis nas duas etapas.
- Manual: X controla a velocidade de rotação da base e Y a elevação da haste, em relação à posição neutra. Zona morta ±3°, velocidade máxima 45°/s. Limites virtuais escolhidos: base −180° a +180°, haste 0° a 90°. Não são limites certificados de atuadores.
- Manipulação direta: arraste as juntas ou sliders; a prévia translúcida não move o modelo comandado até Aplicar posição. A edição pode ser feita desconectada; aplicação exige conexão válida e modo Manual.
- Rotinas: abra Editar rotinas, escolha a rotina, posicione sliders, defina duração em ms, Adicionar passo. Edite células ou selecione um passo e use Editar passo; reordene por arraste ou botões. Salve cada rotina separadamente. Exemplo de sequência preenche passos de demonstração, mas exige salvar. Em Etapa 3, programe elevação, rotação e ajuste final; retorno é independente. Os exemplos são posições virtuais, não trajetórias físicas validadas. Em Etapa 2, mantenha haste em 30°. Durações: 100–60000 ms.
- Os botões próprios só habilitam quando há sequência válida e conexão; confirme condição inicial. A automação interpola posições no tempo, mostra passo e progresso. Não retoma automaticamente após parada. Rotinas são armazenadas em `~/.braco-robotico-ihm/rotina1.txt` e `rotina2.txt`.
- Perda de ANG por 2 s encerra sessão; ausência inicial por 12 s cancela tentativa. A aplicação nunca envia comandos ao Arduino. Parada é virtual, não é um mecanismo de segurança física.

## Arquitetura
`App.java`: interface e estados, calibração, controle, automação e persistência. `ArmView.java`: projeção, juntas arrastáveis e prévia. `RoutineEditor.java`: edição, validação e reordenação. `Protocol.java` e `SerialSession.java`: componentes reaproveitados do projeto validado, parser e leitura serial em thread. A interface trabalha na EDT, em português.

Protocolo: 115200, 8N1, sem controle de fluxo; ANG(x,y,z) em graus, LF ou CRLF. ACE, VEL, TMP reconhecidos pelo parser, não necessários para manipulação. Z não é usado para evitar deriva de proa. O firmware original transmite a cada 200 ms e tem calibração própria na inicialização; a calibração Java é referência adicional do gesto.

## Escopo e pendências
O enunciado solicita protótipo em Figma: `prototipo.svg` é um esboço vetorial importável, não um arquivo nativo Figma nem um protótipo interativo publicado. A interface Java é funcional. A integração com atuadores físicos depende de novo protocolo, limites, controlador e validação física. Nenhuma dessas extensões está no firmware entregue. Consulte VALIDACAO.md para testes efetivamente realizados.
# BracoRobotico
