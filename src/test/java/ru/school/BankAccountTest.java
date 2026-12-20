package ru.school;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты для класса BankAccountTest")
class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {

        account = new BankAccount("Vadim", 1000);
    }

    @ParameterizedTest
    @CsvSource({
            "Vadim, 1000",
            "Tolick, 0",
            "Plyusha, 1",
            "Valera, 100000"
    })
    @DisplayName("Создание счёта с корректными данными")
    void shouldCreateAccount(String owner, long balance) {

        BankAccount account = new BankAccount(owner, balance);

        assertAll(
                () -> assertEquals(owner, account.getOwner()),
                () -> assertEquals(balance, account.getBalance())
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, -100, -1000, Long.MIN_VALUE})
    @DisplayName("Создание счёта с отрицательным балансом")
    void shouldRejectNegativeInitialBalance(long balance) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BankAccount("Vadim", balance)
        );

        assertEquals(
                "Balance cannot be negative",
                exception.getMessage()
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    @DisplayName("Создание счёта с невалидным именем")
    void shouldRejectInvalidOwner(String owner) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BankAccount(owner, 1000)
        );

        assertEquals(
                "Owner cannot be empty",
                exception.getMessage()
        );
    }

    @ParameterizedTest(
            name = "[{index}] Баланс {0} + {1} = {2}"
    )
    @CsvSource({
            "1000, 500, 1500",
            "0, 100, 100",
            "1000, 1, 1001",
            "500, 500, 1000",
            "10000, 20000, 30000"
    })
    @DisplayName("Успешное пополнение счёта")
    void shouldDepositMoney(
            long initialBalance,
            long amount,
            long expectedBalance
    ) {

        BankAccount account =
                new BankAccount("Vadim", initialBalance);

        account.deposit(amount);

        assertEquals(expectedBalance, account.getBalance());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, -100, -1000})
    @DisplayName("Пополнение счёта некорректной суммой")
    void shouldRejectInvalidDepositAmount(long amount) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(amount)
        );

        assertAll(
                () -> assertEquals(
                        "Amount must be positive",
                        exception.getMessage()
                ),
                () -> assertEquals(1000L, account.getBalance())
        );
    }

    @ParameterizedTest(
            name = "[{index}] Баланс {0} - {1} = {2}"
    )
    @CsvSource({
            "1000, 500, 500",
            "1000, 1000, 0",
            "1000, 1, 999",
            "1, 1, 0",
            "10000, 3000, 7000"
    })
    @DisplayName("Успешное снятие денежных средств")
    void shouldWithdrawMoney(
            long initialBalance,
            long amount,
            long expectedBalance
    ) {

        BankAccount account =
                new BankAccount("Vadim", initialBalance);

        account.withdraw(amount);

        assertEquals(expectedBalance, account.getBalance());
    }

    @ParameterizedTest
    @CsvSource({
            "1000, 1001",
            "1000, 5000",
            "0, 1",
            "500, 501"
    })
    @DisplayName("Снятие при недостаточном балансе")
    void shouldRejectWithdrawalWhenFundsAreInsufficient(
            long initialBalance,
            long amount
    ) {

        BankAccount account =
                new BankAccount("Vadim", initialBalance);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> account.withdraw(amount)
        );

        assertAll(
                () -> assertEquals(
                        "Insufficient funds",
                        exception.getMessage()
                ),
                () -> assertEquals(
                        initialBalance,
                        account.getBalance()
                )
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, -100, -1000})
    @DisplayName("Снятие некорректной суммы")
    void shouldRejectInvalidWithdrawalAmount(long amount) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> account.withdraw(amount)
        );

        assertAll(
                () -> assertEquals(
                        "Amount must be positive",
                        exception.getMessage()
                ),
                () -> assertEquals(1000L, account.getBalance())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "1000, 500, true",
            "1000, 1000, true",
            "1000, 1001, false",
            "0, 1, false",
            "1, 1, true"
    })
    @DisplayName("Проверка достаточности денежных средств")
    void shouldCheckAvailableFunds(
            long balance,
            long amount,
            boolean expectedResult
    ) {

        BankAccount account =
                new BankAccount("Vadim", balance);

        boolean actualResult = account.hasEnoughFunds(amount);

        assertAll(
                () -> assertEquals(expectedResult, actualResult),
                () -> assertEquals(balance, account.getBalance())
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, -100})
    @DisplayName("Проверка достаточности некорректной суммы")
    void shouldRejectInvalidAmountWhenCheckingFunds(long amount) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> account.hasEnoughFunds(amount)
        );

        assertAll(
                () -> assertEquals(
                        "Amount must be positive",
                        exception.getMessage()
                ),
                () -> assertEquals(1000L, account.getBalance())
        );
    }

    @ParameterizedTest
    @MethodSource("transferData")
    @DisplayName("Успешный перевод денежных средств")
    void shouldTransferMoney(
            long senderBalance,
            long receiverBalance,
            long amount,
            long expectedSenderBalance,
            long expectedReceiverBalance
    ) {

        BankAccount sender =
                new BankAccount("Vadim", senderBalance);

        BankAccount receiver =
                new BankAccount("Tolick", receiverBalance);

        sender.transfer(receiver, amount);

        assertAll(
                () -> assertEquals(
                        expectedSenderBalance,
                        sender.getBalance()
                ),
                () -> assertEquals(
                        expectedReceiverBalance,
                        receiver.getBalance()
                ),
                () -> assertEquals(
                        senderBalance + receiverBalance,
                        sender.getBalance() + receiver.getBalance()
                )
        );
    }

    static Stream<Arguments> transferData() {

        return Stream.of(
                Arguments.of(1000L, 500L, 300L, 700L, 800L),
                Arguments.of(1000L, 500L, 1000L, 0L, 1500L),
                Arguments.of(1000L, 0L, 1L, 999L, 1L),
                Arguments.of(500L, 500L, 500L, 0L, 1000L)
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, -100, -1000})
    @DisplayName("Перевод некорректной суммы")
    void shouldRejectInvalidTransferAmount(long amount) {

        BankAccount receiver =
                new BankAccount("Tolick", 500);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> account.transfer(receiver, amount)
        );

        assertAll(
                () -> assertEquals(
                        "Amount must be positive",
                        exception.getMessage()
                ),
                () -> assertEquals(1000L, account.getBalance()),
                () -> assertEquals(500L, receiver.getBalance())
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {1001, 1500, 10000})
    @DisplayName("Перевод при недостаточном балансе")
    void shouldRejectTransferWhenFundsAreInsufficient(long amount) {

        BankAccount receiver =
                new BankAccount("Tolick", 500);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> account.transfer(receiver, amount)
        );

        assertAll(
                () -> assertEquals(
                        "Insufficient funds",
                        exception.getMessage()
                ),
                () -> assertEquals(1000L, account.getBalance()),
                () -> assertEquals(500L, receiver.getBalance())
        );
    }

    @Test
    @DisplayName("Перевод на несуществующий счёт")
    void shouldRejectTransferToNullAccount() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> account.transfer(null, 100)
        );

        assertAll(
                () -> assertEquals(
                        "Target account cannot be null",
                        exception.getMessage()
                ),
                () -> assertEquals(1000L, account.getBalance())
        );
    }

    @Test
    @DisplayName("Перевод на собственный счёт")
    void shouldRejectTransferToSameAccount() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> account.transfer(account, 100)
        );

        assertAll(
                () -> assertEquals(
                        "Cannot transfer to the same account",
                        exception.getMessage()
                ),
                () -> assertEquals(1000L, account.getBalance())
        );
    }
}