package br.com.kyberfood.impressora.print

/**
 * O RITMO do envio pelo Bluetooth e quanto esperar antes de FECHAR a conexão.
 *
 * Fechar o Bluetooth joga fora o que ainda está na fila do celular a caminho da impressora.
 * A impressora barata tem memória pequena: enquanto ela imprime devagar, o resto da comanda
 * espera no celular. Se a conexão fecha cedo, o FIM se perde (o QR do entregador sai torto) e,
 * pior, a imagem fica pela metade: a impressora engole o COMEÇO da próxima comanda como se
 * fosse o resto da imagem (a comanda seguinte sai sem cabeçalho, cliente e endereço).
 *
 * Por isso a espera é contada pelo ritmo de uma impressora LENTA, não pelo da conexão.
 * Fica separado do `BluetoothPrinter` para o teste de unidade (sem Android) alcançar.
 */
object PrintPacing {
    /** Pedaço mandado de cada vez, com uma pausa entre eles. */
    const val CHUNK_BYTES = 256
    const val CHUNK_PAUSE_MS = 25L

    /** Folga fixa antes de fechar, mesmo para uma impressão curta. */
    const val CLOSE_DELAY_MS = 800L

    /**
     * Bytes por milissegundo que uma impressora lenta consome. A comanda com o QR do entregador
     * tem ~20 mil bytes (quase tudo imagem): a 4 B/ms a espera é de ~6 s, o bastante para a
     * impressora terminar de imprimir. A conta antiga (20 B/ms) fechava com ~1,6 s.
     */
    const val SLOW_PRINTER_BYTES_PER_MS = 4L

    /** Teto da espera: uma comanda enorme não prende a fila para sempre. */
    const val MAX_DRAIN_MS = 20_000L

    /** Quanto esperar depois do último pedaço enviado antes de fechar a conexão. */
    fun drainWaitMs(totalBytes: Int): Long =
        minOf(CLOSE_DELAY_MS + totalBytes.coerceAtLeast(0) / SLOW_PRINTER_BYTES_PER_MS, MAX_DRAIN_MS)
}
