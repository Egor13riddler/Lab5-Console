package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.OutputtingMessages.OutputProvider;
import Model.Movie;

/** Command to add a new element to the collection. */
public class AddCommand extends AbstractMovieMakerCommand{

    public AddCommand(){
        super("add", "adds new element to collection");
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

        cm.add(movie);
        op.println("New Movie added to collection.");

    }

}
