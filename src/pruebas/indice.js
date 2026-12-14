// jsdom no trae MessageChannel (React lo usa para planificar trabajo). Chrome sí lo trae, así que solo se simula si falta.
if (typeof globalThis.MessageChannel === 'undefined') {
  globalThis.MessageChannel = class {
    constructor() {
      const puerto = () => ({ onmessage: null, postMessage(datos) { setTimeout(() => this.otro.onmessage?.({ data: datos }), 0) } })
      this.port1 = puerto(); this.port2 = puerto()
      this.port1.otro = this.port2; this.port2.otro = this.port1
    }
  }
}

const contexto = import.meta.webpackContext('./', { recursive: true, regExp: /\.spec\.jsx?$/ })
contexto.keys().forEach(contexto)
