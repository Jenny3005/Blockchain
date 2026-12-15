package src.models;

import java.security.PublicKey;
import src.utils.StringUtil;

public class TransactionOutput {

    public String id;
    public PublicKey reciepient;
    public float amount;
    public String parentTransactionId;

    public TransactionOutput(
        PublicKey reciepient,
        float amount,
        String parentTransactionId
    ) {
        this.id = StringUtil.applySha256(
            StringUtil.getStringFromKey(reciepient) +
                Float.toString(amount) +
                parentTransactionId
        );
        this.reciepient = reciepient;
        this.amount = amount;
        this.parentTransactionId = parentTransactionId;
    }

    public boolean outputIsMine(PublicKey publicKey) {
        return publicKey.equals(reciepient);
    }
}
