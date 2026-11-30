package Dto;

import Model.BorrowRecord;
import java.time.LocalDate;

public record BorrowRecordResponse(
        String loanId,
        String readerId,
        String copyId,
        LocalDate borrowedAt,
        LocalDate dueAt,
        LocalDate returnedAt,
        String status
) {
    public static BorrowRecordResponse from(BorrowRecord record) {
        return new BorrowRecordResponse(
                record.getLoanId(),
                record.getReaderId(),
                record.getCopyId(),
                record.getBorrowedAt(),
                record.getDueAt(),
                record.getReturnedAt(),
                record.getStatus());
    }
}
