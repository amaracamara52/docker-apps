import { sha256 } from 'js-sha256';

/** PKCE S256 sur http://IP — crypto.subtle absent hors contexte sécurisé. */
export function ensureCryptoSubtleForPkce(): void {
  if (typeof window === 'undefined') {
    return;
  }

  if (!window.crypto) {
    Object.defineProperty(window, 'crypto', {
      value: {},
      configurable: true,
    });
  }

  const cryptoRef = window.crypto as Crypto & { subtle?: SubtleCrypto };
  if (typeof cryptoRef.subtle?.digest === 'function') {
    return;
  }

  const digest = async (
    algorithm: AlgorithmIdentifier,
    data: BufferSource
  ): Promise<ArrayBuffer> => {
    const name = typeof algorithm === 'string' ? algorithm : algorithm.name;
    if (name !== 'SHA-256') {
      throw new DOMException(`Unsupported algorithm: ${name}`, 'NotSupportedError');
    }
    return sha256.arrayBuffer(toUint8Array(data));
  };

  Object.defineProperty(cryptoRef, 'subtle', {
    value: { digest },
    configurable: true,
  });
}

function toUint8Array(data: BufferSource): Uint8Array {
  if (data instanceof ArrayBuffer) {
    return new Uint8Array(data);
  }
  if (ArrayBuffer.isView(data)) {
    return new Uint8Array(data.buffer, data.byteOffset, data.byteLength);
  }
  return new Uint8Array(data as ArrayBuffer);
}
