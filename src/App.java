package src;

import java.security.Security;
import java.util.ArrayList;
import java.util.HashMap;
import src.models.Bloc;
import src.models.Transaction;
import src.models.TransactionOutput;
import src.models.Wallet;

public class App {

    public static int level = 2;
    public static ArrayList<Bloc> blockchain = new ArrayList<>();
    public static HashMap<String, TransactionOutput> UTXOs = new HashMap<>();
    public static Wallet wallet1;
    public static Wallet wallet2;
    public static Transaction geneseTransaction;

    public static void addBloc(Bloc bloc) {
        bloc.mining(level);
        blockchain.add(bloc);
    }

    /* 

    public static boolean isChainValid() {
        for (int i = 0; i < blockchain.size(); i++) {
            Bloc current = blockchain.get(i);

            // 1. Ici je verifie si le hash fourni par la blockchain correspond au hash (je
            // vais le recalculer)
            if (!current.hash.equals(current.calculateHash())) {
                System.out.println(
                        "Bloc " + (i + 1) + " : hash invalide (contenu modifié)");
                return false;
            }

            // 2. Ici je verifie si le hash du bloc précedent et bien celui à l'interieur de
            // ce bloc
            if (i > 0) {
                Bloc previous = blockchain.get(i - 1);
                if (!current.previousHash.equals(previous.hash)) {
                    System.out.println(
                            "Bloc " + (i + 1) + " : previousHash ne correspond pas");
                    return false;
                }
            }

            // 3. Ici je verifie le minage
            if (!current.hash.substring(0, level).equals("0".repeat(level))) {
                System.out.println("Bloc " + (i + 1) + " : non miné");
                return false;
            }
        }
        return true;
    }
*/
    public static void main(String[] args) {
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        wallet1 = new Wallet();
        wallet2 = new Wallet();
        Wallet fictifWallet = new Wallet();

        geneseTransaction = new Transaction(
                fictifWallet.publicKey,
                wallet1.publicKey,
                50,
                null);
        geneseTransaction.createSignature(fictifWallet.getPrivateKey());
        geneseTransaction.transactionId = "0";
        geneseTransaction.outputs.add(new TransactionOutput(
                geneseTransaction.receiver,
                geneseTransaction.amount,
                geneseTransaction.transactionId));
        UTXOs.put(geneseTransaction.outputs.get(0).id, geneseTransaction.outputs.get(0));

        Bloc geneseBloc = new Bloc("0");
        geneseBloc.addTransactiontoBloc(geneseTransaction);
        addBloc(geneseBloc);

        System.out.println(geneseBloc.hash);
        Bloc bloc1 = new Bloc(geneseBloc.hash);

        Transaction transaction = wallet1.sendFunds(wallet2.publicKey, 1);
        bloc1.addTransactiontoBloc(transaction);
        addBloc(bloc1);

        System.out.println("Après: Wallet 1 : " + wallet1.getBalance());
        System.out.println("Après: Wallet 2 : " + wallet2.getBalance());
        
        //for (Bloc bloc : blockchain) {
        //    System.out.println(bloc);
        //}
        // 1er affichage
        //System.out.println("Blockchain valide ? " + isChainValid());

        // Test de triche
        //blockchain.get(2).previousHash = "triche";
        //System.out.println("Blockchain valide ? " + isChainValid());
    }
}
