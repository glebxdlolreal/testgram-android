package org.telegram.ui.Wallet;

import android.util.Base64;

import org.telegram.tgnet.InputSerializedData;
import org.telegram.tgnet.OutputSerializedData;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLMethod;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.tl.TL_toncenter;

final class WalletNetwork {
    private static final String MAINNET_ENDPOINT = "/testgram/wallet/mainnet/v1";

    private WalletNetwork() {}

    static <T extends TLObject> TLMethod<T> request(boolean testnet, TLMethod<T> method) {
        if (testnet) return method;
        return new TLMethod<T>() {
            @Override
            public void serializeToStream(OutputSerializedData stream) {
                final SerializedData query = new SerializedData();
                try {
                    method.serializeToStream(query);
                    final TL_toncenter.performApiRequest transport = new TL_toncenter.performApiRequest();
                    transport.endpoint = MAINNET_ENDPOINT;
                    transport.post = true;
                    transport.payload = Base64.encodeToString(query.toByteArray(), Base64.NO_WRAP);
                    transport.serializeToStream(stream);
                } finally {
                    query.cleanup();
                }
            }

            @Override
            public T deserializeResponseT(InputSerializedData stream, int constructor, boolean exception) {
                final TL_toncenter.apiResponse result = TL_toncenter.apiResponse.TLdeserialize(stream, constructor, exception);
                if (result == null || result.response == null) return null;
                final SerializedData response = new SerializedData(Base64.decode(result.response.data, Base64.DEFAULT));
                try {
                    return method.deserializeResponseT(response, response.readInt32(exception), exception);
                } finally {
                    response.cleanup();
                }
            }

            @Override
            public void freeResources() {
                method.freeResources();
            }
        };
    }
}
