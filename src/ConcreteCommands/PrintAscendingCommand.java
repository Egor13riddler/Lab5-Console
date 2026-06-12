package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;

/** Command to display all elements sorted by natural ascending order. */
public class PrintAscendingCommand extends AbstractCommand{

    public PrintAscendingCommand(){
        super("printAscending", "display collection elements in ascending order");
    }

    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length != 0){
            op.println("This command doesn't take arguments.");
            return;
        }

        cm.printAscending();
    }

}
