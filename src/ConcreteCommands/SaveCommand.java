package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;

import java.io.IOException;

/** Command to trigger the manager's file saving process. */
public class SaveCommand extends AbstractCommand{

    public SaveCommand(){
        super("save", "saves collection back to file");
    }

    @Override
    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        try {
            context.getCollectionManager().save();
            op.println("Collection successfully saved to file.");
        } catch (IOException e) {
            op.println("Failed to save the collection: " + e.getMessage());
        }


    }
}
