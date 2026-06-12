import ConcreteCommands.*;
import Managers.CollectionManager;
import Managers.CommandManager;
import Managers.Context;
import Managers.MovieCreation.*;
import Managers.OutputtingMessages.*;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Bootstraps the environment, initializes managers, registers commands,
 * and starts the interactive user input loop.
 */
public class Bootstrapper {

    /** The master method that boots up the entire system */
    public void start() {
        String filePath = resolveFilePath();

        CommandManager commandManager = new CommandManager();
        CollectionManager collectionManager = new CollectionManager(filePath);
        collectionManager.load();

        Context context = new Context(
                collectionManager,
                new ConsoleMovieDescription(),
                new ConsoleOutput(),
                commandManager
        );

        registerAllCommands(commandManager);

        runInteractiveLoop(context);
    }

    private String resolveFilePath() {
        String envKey = "MOVIE_CSV";
        String filePath = System.getenv(envKey);

        if (filePath == null || filePath.trim().isEmpty()) {
            filePath = "default_movies.csv";
            System.err.println("WARNING: Environment variable '" + envKey + "' is not set.");
            System.err.println("Defaulting to '" + filePath + "'.");
        }
        return filePath;
    }

    private void registerAllCommands(CommandManager cm) {
        cm.registerCommand(new AddCommand());
        cm.registerCommand(new ShowCommand());
        cm.registerCommand(new ClearCommand());
        cm.registerCommand(new MinByOscarsCountCommand());
        cm.registerCommand(new ExecuteScriptCommand());
        cm.registerCommand(new RemoveByIdCommand());
        cm.registerCommand(new InfoCommand());
        cm.registerCommand(new PrintAscendingCommand());
        cm.registerCommand(new FilterStartsWithNameCommand());
        cm.registerCommand(new RemoveGreaterCommand());
        cm.registerCommand(new RemoveLowerCommand());
        cm.registerCommand(new HelpCommand());
        cm.registerCommand(new AddIfMinCommand());
        cm.registerCommand(new UpdateIdCommand());
        cm.registerCommand(new SaveCommand());
        cm.registerCommand(new ExitCommand());
    }

    private void runInteractiveLoop(Context context) {
        Scanner sc = new Scanner(System.in);
        CommandManager cm = context.getCommandManager();

        while (true) {
            System.out.print("> ");
            try {
                String[] line = sc.nextLine().trim().split("\\s+");
                String command = line[0];

                if (command.isEmpty()) continue;

                String[] arguments = Arrays.copyOfRange(line, 1, line.length);
                cm.executeCommand(command, arguments, context);

            } catch (IllegalArgumentException iae) {
                System.out.println(iae.getMessage());
                //System.out.println("Enter a command.");
            } catch (NoSuchElementException e) {
                System.out.println("\nShutting down...");
                System.exit(0);
                break;
            }
        }
    }
}