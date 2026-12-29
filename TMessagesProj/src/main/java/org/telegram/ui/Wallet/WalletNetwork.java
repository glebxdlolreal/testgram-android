package org.telegram.ui.Wallet;

import org.telegram.tgnet.InputSerializedData;
import org.telegram.tgnet.OutputSerializedData;
import org.telegram.tgnet.TLMethod;
import org.telegram.tgnet.TLObject;

final class WalletNetwork {
    private WalletNetwork() {}

    static <T extends TLObject> TLMethod<T> request(boolean testnet, TLMethod<T> method) {
        if (testnet) return method;
        return new TLMethod<T>() {
            @Override
            public void serializeToStream(OutputSerializedData stream) {
                stream.writeInt32(0x6edfb126);
                stream.writeInt32(-239);
                method.serializeToStream(stream);
            }

            @Override
            public T deserializeResponseT(InputSerializedData stream, int constructor, boolean exception) {
                return method.deserializeResponseT(stream, constructor, exception);
            }

            @Override
            public void freeResources() {
                method.freeResources();
            }
        };
    }
}
