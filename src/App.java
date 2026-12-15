package src;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import src.models.Bloc;
import src.models.TransactionOutput;

public class App {

    public static int level = 2;
    public static ArrayList<Bloc> blockchain = new ArrayList<>();
    public static HashMap<String, TransactionOutput> UTXOs = new HashMap<>();

    public static void addBloc(Bloc bloc) {
        bloc.mining(level);
        blockchain.add(bloc);
    }

    public static boolean isChainValid() {
        for (int i = 0; i < blockchain.size(); i++) {
            Bloc current = blockchain.get(i);

            // 1. Ici je verifie si le hash fourni par la blockchain correspond au hash (je vais le recalculer)
            if (!current.hash.equals(current.calculateHash())) {
                System.out.println(
                    "Bloc " + (i + 1) + " : hash invalide (contenu modifié)"
                );
                return false;
            }

            //2. Ici je verifie si le hash du bloc précedent et bien celui à l'interieur de ce bloc
            if (i > 0) {
                Bloc previous = blockchain.get(i - 1);
                if (!current.previousHash.equals(previous.hash)) {
                    System.out.println(
                        "Bloc " + (i + 1) + " : previousHash ne correspond pas"
                    );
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

    public static void main(String[] args) {
        addBloc(new Bloc("0".repeat(64), "Bloc de genèse"));
        for (int i = 0; i < 4; i++) {
            addBloc(
                new Bloc(blockchain.getLast().hash, "Bloc numero " + (i + 2))
            );
        }
        for (Bloc bloc : blockchain) {
            System.out.println(bloc);
        }
        // 1er affichage
        System.out.println("Blockchain valide ? " + isChainValid());

        // Test de triche
        blockchain.get(2).previousHash = "triche";
        System.out.println("Blockchain valide ? " + isChainValid());
    }
}
