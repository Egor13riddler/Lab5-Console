package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;

/** Command to filter and display movies matching a specific name prefix. */
public class FilterStartsWithNameCommand extends AbstractCommand{

    public FilterStartsWithNameCommand(){
        super("filterStartsWithName", "display elements whose name value begins with the specified substring");
    }

    @Override
    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length==0) {
            op.println("Provide a name to execute this command.");
            return;
        }

        String commandName = String.join(" ", args);

        cm.filterStartsWithName(commandName);
    }
}
