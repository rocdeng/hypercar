package io.github.hypercar.iap2

/** A cancellable RFCOMM connect deadline shared by the timer and the dialing thread. */
internal class PendingDialTimeout {
    private var expired = false
    private var completed = false
    private var close: (() -> Unit)? = null

    @Synchronized fun attach(close: () -> Unit): Boolean {
        if (expired) {
            close()
            return false
        }
        this.close = close
        return true
    }

    @Synchronized fun complete(): Boolean {
        if (expired) return false
        completed = true
        close = null
        return true
    }

    @Synchronized fun expire() {
        if (completed || expired) return
        expired = true
        close?.invoke()
        close = null
    }
}
