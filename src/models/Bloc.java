package src.models;

import java.util.ArrayList;
import java.util.Date;
import src.utils.StringUtil;

public class Bloc {

    public String hash;
    public String previousHash;
    private String merkleRoot;
    private long timestamp;
    private int nonce;
    private ArrayList<Transaction> transactions = new ArrayList<>();

    @Override
    public String toString() {
        return StringUtil.getJson(this);
    }

    public Bloc(String previousHash) {
        this.previousHash = previousHash;
        this.timestamp = new Date().getTime() / 1000; // Initialise l'heure actuelle
        this.hash = calculateHash(); // Calcule le hash dès la création
    }

    public String calculateHash() {
        return StringUtil.applySha256(
                previousHash +
                        merkleRoot +
                        Long.toString(timestamp) +
                        Integer.toString(nonce));
    }

    public void mining(int difficulty) {
        String target = new String(new char[difficulty]).replace('\0', '0');
        merkleRoot = StringUtil.getMerkleRoot(transactions);
        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }

        System.out.println("Bloc miné : " + hash);
    }

    public boolean addTransactiontoBloc(Transaction transaction) {
        if (transaction == null) {
            return false;
        }
        if (!"0".equals(previousHash)) {
            if (!transaction.processTransaction()) {
                System.out.println("Transaction non ajoutée car non traitée");
                return false;
            }
        }
        transactions.add(transaction);
        System.out.println("Transaction ajoutée au bloc");
        return true;
    }
}
