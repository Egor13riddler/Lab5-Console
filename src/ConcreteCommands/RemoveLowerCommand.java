package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;
import Model.Movie;

/** Command to remove all movies logically lesser than a generated comparison movie. */
public class RemoveLowerCommand extends AbstractMovieMakerCommand{

    public RemoveLowerCommand(){
        super("removeLower", "remove all elements from a collection that are less than provided element");
    }

    @Override
    public void execute(String[] args, Context context){
        CollectionManager cm = context.getCollectionManager();
        OutputProvider op = context.getOutputProvider();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        Movie movie = createMovie(context.getMovieDescriptionProvider());

        op.println(cm.removeLower(movie) + " elements have deen removed.");
    }
}
