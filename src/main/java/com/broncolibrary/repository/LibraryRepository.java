package com.broncolibrary.repository;

import com.broncolibrary.model.LibraryData;

public interface LibraryRepository {
    void save(LibraryData data);
    LibraryData load();
}
