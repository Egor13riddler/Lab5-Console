package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;
import Model.Movie;

/** Command to remove a movie from the collection based on its unique ID. */
public class RemoveByIdCommand extends AbstractCommand {

    public RemoveByIdCommand(){
        super("removeById", "remove an element from a collection by its id");
    }

    @Override
    public void execute(String[] args, Context context) {
        long id;
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        try {
            id = Long.parseLong(args[0]);
        } catch (NumberFormatException e) {
            op.println("Provide a correct id.");
            return;
        } catch (ArrayIndexOutOfBoundsException e) {
            op.println("Provide a required id.");
            return;
        }

        Movie theMovie = cm.findById(id);
        if (theMovie == null) {
            op.print("Movie with ID " + id + " not found.");
            return;
        }

        cm.remove(theMovie);
        op.println("Movie with id: " + args[0] + " was removed.");

    }

}
