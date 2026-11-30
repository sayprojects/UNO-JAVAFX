package de.uniks.pmst25.project.model;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Collection;
import java.beans.PropertyChangeSupport;

public class Scoreboard
{
   public static final String PROPERTY_PLAYERS = "players";
   protected PropertyChangeSupport listeners;
   private List<ScoreboardPlayer> players;

   public List<ScoreboardPlayer> getPlayers()
   {
      return this.players != null ? Collections.unmodifiableList(this.players) : Collections.emptyList();
   }

   public Scoreboard withPlayers(ScoreboardPlayer value)
   {
      if (this.players == null)
      {
         this.players = new ArrayList<>();
      }
      if (!this.players.contains(value))
      {
         this.players.add(value);
         this.firePropertyChange(PROPERTY_PLAYERS, null, value);
      }
      return this;
   }

   public Scoreboard withPlayers(ScoreboardPlayer... value)
   {
      for (final ScoreboardPlayer item : value)
      {
         this.withPlayers(item);
      }
      return this;
   }

   public Scoreboard withPlayers(Collection<? extends ScoreboardPlayer> value)
   {
      for (final ScoreboardPlayer item : value)
      {
         this.withPlayers(item);
      }
      return this;
   }

   public Scoreboard withoutPlayers(ScoreboardPlayer value)
   {
      if (this.players != null && this.players.remove(value))
      {
         this.firePropertyChange(PROPERTY_PLAYERS, value, null);
      }
      return this;
   }

   public Scoreboard withoutPlayers(ScoreboardPlayer... value)
   {
      for (final ScoreboardPlayer item : value)
      {
         this.withoutPlayers(item);
      }
      return this;
   }

   public Scoreboard withoutPlayers(Collection<? extends ScoreboardPlayer> value)
   {
      for (final ScoreboardPlayer item : value)
      {
         this.withoutPlayers(item);
      }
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

   public void removeYou()
   {
      this.withoutPlayers(new ArrayList<>(this.getPlayers()));
   }
}
