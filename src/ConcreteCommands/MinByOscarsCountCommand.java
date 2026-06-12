package ConcreteCommands;

import Managers.CollectionManager;
import Managers.CommandManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;

/** Command to print the movie with the fewest Oscars. */
public class MinByOscarsCountCommand extends AbstractCommand{

    public MinByOscarsCountCommand(){
        super("minByOscarsCount", "display any object from the collection whose oscarsCount value is minimal");
    }

    @Override
    public void execute(String [] args, Context context){

        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        if (!cm.isEmptyCollection()) cm.minByOscarsCount();
        else op.println("Collection is empty.");
    }

}
