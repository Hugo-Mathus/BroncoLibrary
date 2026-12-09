package com.broncolibrary;

import com.broncolibrary.facade.LibraryFacade;
import com.broncolibrary.repository.*;
import com.broncolibrary.ui.LibraryMenu;
import java.nio.file.Path;

public final class Main {
    public static void main(String[] args) {
        try {
            Path path = Path.of(args.length == 0 ? "library-data.json" : args[0]);
            new LibraryMenu(new LibraryFacade(new FileStorageAdapter(new FileStorage(path)))).run();
        } catch (RuntimeException e) {
            System.err.println("Application error: " + e.getMessage());
        }
    }
}
