package br.com.mpu6050;

import com.fazecast.jSerialComm.SerialPort;
import java.util.function.Consumer;

/** One worker owns the port. Closing is requested without blocking the EDT. */
public final class SerialSession {
    private volatile boolean stopped;
    public void stop() { stopped = true; }
    public void run(String name, Consumer<String> lines, Consumer<String> status, Runnable finished) {
        SerialPort port = null;
        try {
            port = SerialPort.getCommPort(name);
            port.setComPortParameters(115200, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
            port.setFlowControl(SerialPort.FLOW_CONTROL_DISABLED);
            port.setComPortTimeouts(SerialPort.TIMEOUT_NONBLOCKING, 0, 0);
            if (stopped) return;
            if (!port.openPort()) throw new IllegalStateException("Não foi possível abrir a porta. Feche o Monitor Serial e confira permissões.");
            status.accept("Conectado a " + name + " · 115200 baud");
            var framer = new Protocol.Framer();
            byte[] buffer = new byte[2048];
            while (!stopped) {
                int available = port.bytesAvailable();
                if (available < 0 || !port.isOpen()) throw new IllegalStateException("Porta removida ou indisponível.");
                if (available > 0) {
                    int n = port.readBytes(buffer, Math.min(buffer.length, available));
                    if (n < 0) throw new IllegalStateException("Falha na leitura serial.");
                    if (n > 0) framer.accept(buffer, n, lines);
                } else Thread.sleep(10);
            }
        } catch (Exception ex) {
            if (!stopped) status.accept("Erro: " + ex.getMessage());
        } finally {
            if (port != null && port.isOpen()) port.closePort();
            if (stopped) status.accept("Desconectado");
            finished.run();
        }
    }
}
