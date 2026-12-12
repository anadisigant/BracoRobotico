# Validação da entrega

Compilação executada com OpenJDK 21, `javac --release 17 -encoding UTF-8`, usando as classes jSerialComm presentes no JAR do monitor fornecido. JAR executável empacotado com essa dependência e os novos arquivos compilados. Maven não estava instalado no ambiente; `mvn clean package` não foi executado. A abertura da interface foi testada em Xvfb.

Teste de integração `testes/Smoke.java` executado com sucesso (PASS): parser ANG e rejeição de NaN, conexão de demonstração, calibração estável, movimento por inclinação simulada, parada, interpolação de sequência de dois passos, persistência local, alternância de etapas. O teste aciona parte dos estados diretamente para não depender de diálogos modais; não equivale a teste manual de todos os controles.

## Rastreabilidade
| Requisito | Implementação | Observação |
|---|---|---|
| RF001 | Listagem USB, validação ANG, timeout | USB físico não testado |
| RF002 | Referência neutra, amostras estáveis por 2 s | Simulação testada |
| RF003 | Seleção de junta, ativação, limites | Modelo virtual |
| RF004 | Arraste de juntas, sliders e prévia, aplicar | Sem acionamento físico |
| RF005 | Editor, inclusão, edição, remoção, reordenação e arquivos locais | Persistência testada; diálogos e drag-and-drop não testados manualmente |
| RF006–007 | Dois botões, confirmação e execução interpolada | Motor de sequência testado; trajetórias físicas não validadas |
| RF008 | Parar, reconhecimento, timeout | Sem envio de parada física (firmware não suporta) |
| RF009 | Estado, ângulos, modo, passo e progresso | Posição virtual, sem feedback físico |
| RF010 | Encerramento, liberação serial solicitada e rotinas salvas | Editor modal trata alterações pendentes; encerramento serial físico não testado |

Guidelines: organização em três áreas, cores de estado, controles condicionais, prévia, bloqueio durante rotina, botões próprios e mensagens textuais. Implementação parcial dos detalhes de G004/G006/G012: diálogos padrão Swing podem variar em ordem/ícones; mensagens de edição aparecem no rodapé do editor em vez de junto de cada célula. Protótipo SVG importável no Figma; não há protótipo nativo nem validação com usuários.

## Repetir o teste (Linux com Xvfb)
```
mkdir -p build-test
javac --release 17 -cp dist/braco-robotico-ihm-1.0.0.jar -d build-test testes/Smoke.java
xvfb-run -a java -cp dist/braco-robotico-ihm-1.0.0.jar:build-test br.com.mpu6050.Smoke
```
No Windows, use `;` no classpath e execute sem xvfb-run em sessão gráfica.
