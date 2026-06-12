package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;

/** Command to print all elements currently in the collection. */
public class ShowCommand extends AbstractCommand{

    public ShowCommand(){
        super("show", "print all elements of a collection to standard output in string form");
    }

    @Override
    public void execute(String[] args, Context context) {
        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        if(!cm.isEmptyCollection()) {
            cm.show();
            return;
        }

        op.println("The collection is empty.");
    }
}
