package ConcreteCommands;

import Managers.CollectionManager;
import Managers.Context;
import Managers.MovieCreation.MovieDescriptionProvider;
import Managers.OutputtingMessages.OutputProvider;
import Model.Movie;
import Model.Person;

/** * Command to update an existing movie while maintaining its original ID. */
public class UpdateIdCommand extends AbstractMovieMakerCommand {

    public UpdateIdCommand(){
        super("updateId", "update the value of the collection element whose id is equal to the given one");
    }

    /**
     * Builds a new Movie utilizing the Builder pattern while injecting a pre-existing ID.
     *
     * @param provider The input provider.
     * @param id       The existing ID to persist into the new Movie.
     * @return The updated Movie object.
     */
    protected Movie createMovie(MovieDescriptionProvider provider, Long id){
        return new Movie.Builder()
                .id(id)
                .name(provider.askName())
                .coordinates(provider.askCoordinates())
                .oscars(provider.askOscarsCount())
                .length(provider.askLength())
                .genre(provider.askMovieGenre())
                .rating(provider.askMpaaRating())
                .operator(provider.askPerson())
                .creationDate()
                .build();
    }

    @Override
    public void execute(String[] args, Context context){
        long id;
        OutputProvider op = context.getOutputProvider();
        CollectionManager cm = context.getCollectionManager();

        try {
            id = Long.parseLong(args[0]);
        } catch (NumberFormatException e) {
            op.println("Provide a correct id.");
            return;
        } catch (ArrayIndexOutOfBoundsException e) {
            op.println("Provide a required id.");
            return;
        }

        Movie oldMovie = cm.findById(id);
        if (oldMovie == null) {
            op.print("Movie with ID " + id + " not found.");
            return;
        }

        String oldPassport = null;
        if (oldMovie.getOperator() != null) {
            oldPassport = oldMovie.getOperator().getPassportId();
        }

        Person.restorePassportId(oldPassport);

        try {
            Movie movie = createMovie(context.getMovieDescriptionProvider(), id);
            cm.updateId(id, movie);
            op.println("Movie with id: " + args[0] + " was updated.");
        }catch (IllegalArgumentException iae){
            Person.storePassportId(oldPassport);
            op.println("Update failed: " + iae.getMessage());
        }

    }
}
