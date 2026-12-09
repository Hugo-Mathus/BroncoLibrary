package com.broncolibrary.service;

import com.broncolibrary.model.*;
import java.util.*;

public final class MemberService {
    private final LibraryData libraryData;
    public MemberService(LibraryData data) { libraryData = data; }

    public void registerMember(Member member) {
        Objects.requireNonNull(member);
        if (libraryData.getMembers().stream().anyMatch(m -> m.getId().equals(member.getId())))
            throw new IllegalArgumentException("Duplicate member ID.");
        libraryData.getMembers().add(member);
    }

    public Member findMember(String id) {
        return libraryData.getMembers().stream().filter(m -> m.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + id));
    }

    public List<Member> getAllMembers() { return List.copyOf(libraryData.getMembers()); }
}
