package be.kdg.integration3.pawth;


import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.repository.route.RouteRepository;
import be.kdg.integration3.pawth.service.WalkHistoryServiceImpl;
import io.cucumber.java.en.*;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class WalkingHistorySteps {

    private RouteRepository routeRepository;
    private WalkHistoryServiceImpl walkHistoryService;

    private List<WalkedRoute> historyResult;
    private WalkedRoute singleResult;

    private ArgumentCaptor<String> noteCaptor = ArgumentCaptor.forClass(String.class);
    private ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);

    @Given("the user with id {int} has two walked routes")
    public void user_has_two_walks(int userId) {
        routeRepository = mock(RouteRepository.class);
        walkHistoryService = new WalkHistoryServiceImpl(routeRepository);

        WalkedRoute r1 = new WalkedRoute();
        WalkedRoute r2 = new WalkedRoute();

        when(routeRepository.findByUserIdOrderByStartedAtDesc(userId)).thenReturn(List.of(r1, r2));
    }

    @When("I request the walk history for user {int}")
    public void request_walk_history(int userId) {
        historyResult = walkHistoryService.getWalkHistory(userId);
    }

    @Then("I should receive {int} walked routes")
    public void should_receive_walk_count(int expected) {
        assertThat(historyResult).hasSize(expected);
    }


    @Given("a walked route exists with id {int}")
    public void walked_route_exists(int id) {
        routeRepository = mock(RouteRepository.class);
        walkHistoryService = new WalkHistoryServiceImpl(routeRepository);

        WalkedRoute route = new WalkedRoute();
        when(routeRepository.findById(id)).thenReturn(Optional.of(route));
    }

    @Given("no walked route exists with id {int}")
    public void no_walked_route_exists(int id) {
        routeRepository = mock(RouteRepository.class);
        walkHistoryService = new WalkHistoryServiceImpl(routeRepository);

        when(routeRepository.findById(id)).thenReturn(Optional.empty());
    }

    @When("I request walked route {int}")
    public void request_walked_route(int id) {
        singleResult = walkHistoryService.getWalkById(id);
    }

    @Then("the walked route should be returned")
    public void walked_route_should_be_returned() {
        assertThat(singleResult).isNotNull();
    }

    @Then("the result should be null")
    public void result_should_be_null() {
        assertThat(singleResult).isNull();
    }

    @When("I update walk {int} with note {string}")
    public void update_note(int id, String note) {
        walkHistoryService.updateNote((long) id, note);
        verify(routeRepository).updateNoteById(idCaptor.capture(), noteCaptor.capture());
    }

    @Then("the note should be updated to {string}")
    public void note_should_be_updated(String expected) {
        assertThat(noteCaptor.getValue()).isEqualTo(expected);
    }

    @Then("the note should be updated to null")
    public void note_should_be_updated_null() {
        assertThat(noteCaptor.getValue()).isNull();
    }
}