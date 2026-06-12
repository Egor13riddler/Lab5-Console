package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;
import Model.Movie;

/** Command to completely clear the collection. */
public class ClearCommand extends AbstractCommand{

    public ClearCommand(){
        super("clear", "clear collection");
    }

    @Override
    public void execute(String[] args,  Context context) {
        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        cm.clear();

        op.println("Movie collection emptied.");
    }
}
