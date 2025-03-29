package backend.academy.bot;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import backend.academy.bot.component.StateEnum;
import backend.academy.bot.component.UpdatesHandler;
import backend.academy.bot.component.command.Command;
import backend.academy.bot.component.command.ListCommand;
import backend.academy.bot.repository.InMemoryStateRepository;
import backend.academy.bot.service.BotService;
import backend.academy.bot.service.StatesService;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class BotApplicationTests {

    // Тест корректного сохранения и извлечения состояния пользователя.
    @Test
    public void testStateRepository() {
        InMemoryStateRepository stateRepo = new InMemoryStateRepository();
        long chatId = 100L;
        backend.academy.bot.model.State state = new backend.academy.bot.model.State(StateEnum.WAITING_FOR_URL);
        stateRepo.setState(chatId, state);
        assertEquals(state, stateRepo.getState(chatId));
        stateRepo.removeState(chatId);
        assertNull(stateRepo.getState(chatId));
    }

    // Тест обработки неизвестной команды через UpdatesHandler.
    @Test
    public void testUnknownCommandHandling() {
        Update update = createFakeUpdate(200L, "/unknown");
        List<Command> commands = new ArrayList<>();
        // Моки для BotService и StatesService
        BotService botService = mock(BotService.class);
        StatesService statesService = mock(StatesService.class);
        when(statesService.getState(200L)).thenReturn(null);
        UpdatesHandler handler = new UpdatesHandler(commands, botService, statesService);
        SendMessage response = handler.handle(update);
        String text = response.getParameters().get("text").toString();
        assertTrue(text.contains("Команда не найдена"));
    }

    // Тест корректного форматирования команды /list.
    @Test
    public void testListCommandFormatting() {
        BotService botService = mock(BotService.class);
        long chatId = 300L;
        ListLinksResponse listLinksResponse = new ListLinksResponse(
                List.of(
                        new LinkResponse(chatId, "https://github.com/user/repo1", List.of("java"), List.of("filter1")),
                        new LinkResponse(
                                chatId,
                                "https://stackoverflow.com/questions/1234567/question",
                                List.of("so"),
                                List.of("filter2"))),
                2);
        when(botService.getLinks(chatId)).thenReturn(listLinksResponse);
        ListCommand listCommand = new ListCommand(botService);
        Update update = createFakeUpdate(chatId, "/list");
        SendMessage response = listCommand.handle(update);
        String text = response.getParameters().get("text").toString();
        assertTrue(text.contains("1. https://github.com/user/repo1"));
        assertTrue(text.contains("2. https://stackoverflow.com/questions/1234567/question"));
    }

    // Вспомогательный метод для создания фиктивного Update.
    private Update createFakeUpdate(long chatId, String messageText) {
        Chat chat = mock(Chat.class);
        when(chat.id()).thenReturn(chatId);
        Message message = mock(Message.class);
        when(message.chat()).thenReturn(chat);
        when(message.text()).thenReturn(messageText);
        Update update = mock(Update.class);
        when(update.message()).thenReturn(message);
        return update;
    }
}
