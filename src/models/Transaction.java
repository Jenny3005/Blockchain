package src.models;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.Date;
import src.App;
import src.utils.StringUtil;

public class Transaction {

    public String transactionId;
    public PublicKey sender;
    public PublicKey receiver;
    public float amount;
    public long timestamp;
    public byte[] signature;
    public ArrayList<TransactionOutput> outputs = new ArrayList<>();
    public ArrayList<TransactionInput> inputs = new ArrayList<>();

    public Transaction(
        PublicKey sender,
        PublicKey receiver,
        float amount,
        ArrayList<TransactionInput> inputs
    ) {
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
        this.inputs = inputs;
        this.timestamp = new Date().getTime() / 1000;
    }

    public void createSignature(PrivateKey privateKey) {
        String data =
            StringUtil.getStringFromKey(sender) +
            StringUtil.getStringFromKey(receiver) +
            Float.toString(amount) +
            Long.toString(timestamp);
        signature = StringUtil.applyECDSASig(privateKey, data);
    }

    public boolean verifySignature() {
        String data =
            StringUtil.getStringFromKey(sender) +
            StringUtil.getStringFromKey(receiver) +
            Float.toString(amount) +
            Long.toString(timestamp);
        return StringUtil.verifyECDSASig(sender, data, signature);
    }

    public float getTotalTransactionInput() {
        float somme = 0;
        for (TransactionInput i : inputs) {
            if (i.utxo == null) {
                continue;
            }
            somme = somme + i.utxo.amount;
        }
        return somme;
    }

    public String calculateHash() {
        return StringUtil.applySha256(
            StringUtil.getStringFromKey(sender) +
                StringUtil.getStringFromKey(receiver) +
                Float.toString(amount) +
                Long.toString(timestamp)
        );
    }

    public boolean processTransaction() {
        if (!verifySignature()) {
            System.out.println("Identité non valide");
            return false;
        }
        for (TransactionInput i : inputs) {
            i.utxo = App.UTXOs.get(i.transactionOutputId);
        }
        if (getTotalTransactionInput() < amount) {
            System.out.println("Solde insuffisant !!!");
            return false;
        }
        float reliquat = getTotalTransactionInput() - amount;
        transactionId = calculateHash();

        outputs.add(new TransactionOutput(receiver, amount, transactionId));
        if (reliquat > 0) {
            outputs.add(new TransactionOutput(sender, reliquat, transactionId));
        }

        for (TransactionInput i : inputs) {
            if (i.utxo == null) {
                continue;
            }
            App.UTXOs.remove(i.utxo.id);
        }
        for (TransactionOutput o : outputs) {
            App.UTXOs.put(o.id, o);
        }

        return true;
    }
}
