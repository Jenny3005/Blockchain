package src.models;

import java.util.ArrayList;
import java.util.Date;
import src.utils.StringUtil;

public class Bloc {

    public String hash;
    public String previousHash;
    public String merkleRoot;
    public ArrayList<Transaction> transactions = new ArrayList<>();
    private long timestamp;
    private int nonce;

    @Override
    public String toString() {
        return StringUtil.getJson(this);
    }

    public Bloc(String previousHash) {
        this.previousHash = previousHash;
        this.timestamp = new Date().getTime() / 1000; // Initialise l'heure actuelle
        this.hash = createHash(); // Calcule le hash dès la création
    }

    public String calculateHash() {
        return createHash();
    }

    private String createHash() {
        return StringUtil.applySha256(
            previousHash +
                merkleRoot +
                Long.toString(timestamp) +
                Integer.toString(nonce)
        );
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

    public boolean addTransactionToBloc(Transaction transac) {
        if (transac == null) {
            return false;
        }
        if (!"0".equals(previousHash)) {
            if (!transac.processTransaction()) {
                System.out.println("Transaction non ajoutée car non traitée");
                return false;
            }
        }
        transactions.add(transac);
        System.out.println("Transaction ajoutée au bloc");
        return true;
    }
}
