package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;
import Model.Movie;

/** Command to conditionally add an element if it is the smallest in the collection. */
public class AddIfMinCommand extends AbstractMovieMakerCommand{

    public AddIfMinCommand(){
        super("addIfMin", "add a new element to a collection if its less than the smallest element in that collection");
    }

    @Override
    public void execute(String[] args, Context context){
        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        if (args.length!=0) {
            op.println("This command doesn't take arguments.");
            return;
        }

        Movie movie = createMovie(context.getMovieDescriptionProvider());

        if (!cm.addIfMin(movie)) op.println("Movie wasn't added to collection.");
        else op.println("Movie successfully added to collection.");

    }
}
