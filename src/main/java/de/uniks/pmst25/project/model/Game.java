package de.uniks.pmst25.project.model;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Collections;
import java.util.Collection;
import java.beans.PropertyChangeSupport;

public class Game
{
   public static final String PROPERTY_NAME = "name";
   public static final String PROPERTY_GAME_STATE = "gameState";
   public static final String PROPERTY_CURRENT_COLOR = "currentColor";
   public static final String PROPERTY_CURRENT_NUMBER = "currentNumber";
   public static final String PROPERTY_WINNER = "winner";
   public static final String PROPERTY_DRAW_PILE = "drawPile";
   public static final String PROPERTY_DISCARD_PILE = "discardPile";
   public static final String PROPERTY_PLAYERS = "players";
   public static final String PROPERTY_CLOCKWISE = "clockwise";
   public static final String PROPERTY_CURRENT_PLAYER = "currentPlayer";
   public static final String PROPERTY_SCOREBOARD = "scoreboard";
   private String name;
   private String gameState;
   private String currentColor;
   private int currentNumber;
   private Player winner;
   private List<Card> drawPile;
   private List<Card> discardPile;
   private List<Player> players;
   protected PropertyChangeSupport listeners;
   private boolean clockwise;
   private Player currentPlayer;
   private Scoreboard scoreboard;

   public String getName()
   {
      return this.name;
   }

   public Game setName(String value)
   {
      if (Objects.equals(value, this.name))
      {
         return this;
      }

      final String oldValue = this.name;
      this.name = value;
      this.firePropertyChange(PROPERTY_NAME, oldValue, value);
      return this;
   }

   public String getGameState()
   {
      return this.gameState;
   }

   public Game setGameState(String value)
   {
      if (Objects.equals(value, this.gameState))
      {
         return this;
      }

      final String oldValue = this.gameState;
      this.gameState = value;
      this.firePropertyChange(PROPERTY_GAME_STATE, oldValue, value);
      return this;
   }

   public String getCurrentColor()
   {
      return this.currentColor;
   }

   public Game setCurrentColor(String value)
   {
      if (Objects.equals(value, this.currentColor))
      {
         return this;
      }

      final String oldValue = this.currentColor;
      this.currentColor = value;
      this.firePropertyChange(PROPERTY_CURRENT_COLOR, oldValue, value);
      return this;
   }

   public int getCurrentNumber()
   {
      return this.currentNumber;
   }

   public Game setCurrentNumber(int value)
   {
      if (value == this.currentNumber)
      {
         return this;
      }

      final int oldValue = this.currentNumber;
      this.currentNumber = value;
      this.firePropertyChange(PROPERTY_CURRENT_NUMBER, oldValue, value);
      return this;
   }

   public Player getWinner()
   {
      return this.winner;
   }

   public Game setWinner(Player value)
   {
      if (Objects.equals(value, this.winner))
      {
         return this;
      }

      final Player oldValue = this.winner;
      this.winner = value;
      this.firePropertyChange(PROPERTY_WINNER, oldValue, value);
      return this;
   }

   public List<Card> getDrawPile()
   {
      return this.drawPile != null ? Collections.unmodifiableList(this.drawPile) : Collections.emptyList();
   }

   public Game withDrawPile(Card value)
   {
      if (this.drawPile == null)
      {
         this.drawPile = new ArrayList<>();
      }
      if (this.drawPile.add(value))
      {
         this.firePropertyChange(PROPERTY_DRAW_PILE, null, value);
      }
      return this;
   }

   public Game withDrawPile(Card... value)
   {
      for (final Card item : value)
      {
         this.withDrawPile(item);
      }
      return this;
   }

   public Game withDrawPile(Collection<? extends Card> value)
   {
      for (final Card item : value)
      {
         this.withDrawPile(item);
      }
      return this;
   }

   public Game withoutDrawPile(Card value)
   {
      if (this.drawPile != null && this.drawPile.removeAll(Collections.singleton(value)))
      {
         this.firePropertyChange(PROPERTY_DRAW_PILE, value, null);
      }
      return this;
   }

   public Game withoutDrawPile(Card... value)
   {
      for (final Card item : value)
      {
         this.withoutDrawPile(item);
      }
      return this;
   }

   public Game withoutDrawPile(Collection<? extends Card> value)
   {
      for (final Card item : value)
      {
         this.withoutDrawPile(item);
      }
      return this;
   }

   public List<Card> getDiscardPile()
   {
      return this.discardPile != null ? Collections.unmodifiableList(this.discardPile) : Collections.emptyList();
   }

   public Game withDiscardPile(Card value)
   {
      if (this.discardPile == null)
      {
         this.discardPile = new ArrayList<>();
      }
      if (this.discardPile.add(value))
      {
         this.firePropertyChange(PROPERTY_DISCARD_PILE, null, value);
      }
      return this;
   }

   public Game withDiscardPile(Card... value)
   {
      for (final Card item : value)
      {
         this.withDiscardPile(item);
      }
      return this;
   }

   public Game withDiscardPile(Collection<? extends Card> value)
   {
      for (final Card item : value)
      {
         this.withDiscardPile(item);
      }
      return this;
   }

   public Game withoutDiscardPile(Card value)
   {
      if (this.discardPile != null && this.discardPile.removeAll(Collections.singleton(value)))
      {
         this.firePropertyChange(PROPERTY_DISCARD_PILE, value, null);
      }
      return this;
   }

   public Game withoutDiscardPile(Card... value)
   {
      for (final Card item : value)
      {
         this.withoutDiscardPile(item);
      }
      return this;
   }

   public Game withoutDiscardPile(Collection<? extends Card> value)
   {
      for (final Card item : value)
      {
         this.withoutDiscardPile(item);
      }
      return this;
   }

   public List<Player> getPlayers()
   {
      return this.players != null ? Collections.unmodifiableList(this.players) : Collections.emptyList();
   }

   public Game withPlayers(Player value)
   {
      if (this.players == null)
      {
         this.players = new ArrayList<>();
      }
      if (!this.players.contains(value))
      {
         this.players.add(value);
         value.setGame(this);
         this.firePropertyChange(PROPERTY_PLAYERS, null, value);
      }
      return this;
   }

   public Game withPlayers(Player... value)
   {
      for (final Player item : value)
      {
         this.withPlayers(item);
      }
      return this;
   }

   public Game withPlayers(Collection<? extends Player> value)
   {
      for (final Player item : value)
      {
         this.withPlayers(item);
      }
      return this;
   }

   public Game withoutPlayers(Player value)
   {
      if (this.players != null && this.players.remove(value))
      {
         value.setGame(null);
         this.firePropertyChange(PROPERTY_PLAYERS, value, null);
      }
      return this;
   }

   public Game withoutPlayers(Player... value)
   {
      for (final Player item : value)
      {
         this.withoutPlayers(item);
      }
      return this;
   }

   public Game withoutPlayers(Collection<? extends Player> value)
   {
      for (final Player item : value)
      {
         this.withoutPlayers(item);
      }
      return this;
   }

   public boolean isClockwise()
   {
      return this.clockwise;
   }

   public Game setClockwise(boolean value)
   {
      if (value == this.clockwise)
      {
         return this;
      }

      final boolean oldValue = this.clockwise;
      this.clockwise = value;
      this.firePropertyChange(PROPERTY_CLOCKWISE, oldValue, value);
      return this;
   }

   public Player getCurrentPlayer()
   {
      return this.currentPlayer;
   }

   public Game setCurrentPlayer(Player value)
   {
      if (this.currentPlayer == value)
      {
         return this;
      }

      final Player oldValue = this.currentPlayer;
      this.currentPlayer = value;
      this.firePropertyChange(PROPERTY_CURRENT_PLAYER, oldValue, value);
      return this;
   }

   public Scoreboard getScoreboard()
   {
      return this.scoreboard;
   }

   public Game setScoreboard(Scoreboard value)
   {
      if (this.scoreboard == value)
      {
         return this;
      }

      final Scoreboard oldValue = this.scoreboard;
      this.scoreboard = value;
      this.firePropertyChange(PROPERTY_SCOREBOARD, oldValue, value);
      return this;
   }

   public boolean firePropertyChange(String propertyName, Object oldValue, Object newValue)
   {
      if (this.listeners != null)
      {
         this.listeners.firePropertyChange(propertyName, oldValue, newValue);
         return true;
      }
      return false;
   }

   public PropertyChangeSupport listeners()
   {
      if (this.listeners == null)
      {
         this.listeners = new PropertyChangeSupport(this);
      }
      return this.listeners;
   }

   @Override
   public String toString()
   {
      final StringBuilder result = new StringBuilder();
      result.append(' ').append(this.getName());
      result.append(' ').append(this.getGameState());
      result.append(' ').append(this.getCurrentColor());
      return result.substring(1);
   }

   public void removeYou()
   {
      this.withoutPlayers(new ArrayList<>(this.getPlayers()));
      this.setCurrentPlayer(null);
      this.setScoreboard(null);
   }
}