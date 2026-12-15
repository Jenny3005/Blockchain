package src.models;

import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import src.App;

public class Wallet {

    private PrivateKey privateKey;
    public PublicKey publicKey;
    public HashMap<String, TransactionOutput> UTXOs = new HashMap<>();

    public void generateKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance(
                    "ECDSA",
                    "BC");
            SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
            ECGenParameterSpec ecSpec = new ECGenParameterSpec("prime192v1");
            // Initialize the key generator and generate a KeyPair
            keyGen.initialize(ecSpec, random); // 256
            KeyPair keyPair = keyGen.generateKeyPair();
            // Set the public and private keys from the keyPair
            privateKey = keyPair.getPrivate();
            publicKey = keyPair.getPublic();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Wallet() {
        generateKeyPair();
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public float getBalance() {
        float balance = 0;
        for (Map.Entry<String, TransactionOutput> item : App.UTXOs.entrySet()) {
            TransactionOutput transac = item.getValue();
            if (transac.outputIsMine(publicKey)) {
                UTXOs.put(transac.id, transac);
                balance += transac.amount;
            }
        }
        return balance;
    }

    public Transaction sendFunds(PublicKey receiver, float amount) {
        if (getBalance() < amount) {
            System.out.println("Solde insuffisant pour envoyer des fonds");
            return null;
        }
        ArrayList<TransactionInput> inputs = new ArrayList<>();
        float total = 0;
        for (Map.Entry<String, TransactionOutput> item : UTXOs.entrySet()) {
            TransactionOutput transac = item.getValue();
            total += transac.amount;
            inputs.add(new TransactionInput(transac.id));
            if (total > amount) {
                break;
            }
        }
        Transaction tr = new Transaction(
                publicKey,
                receiver,
                amount,
                inputs);
        tr.createSignature(privateKey);
        for (TransactionInput i : inputs) {
            UTXOs.remove(i.transactionOutputId);
        }
        return tr;
    }
}
