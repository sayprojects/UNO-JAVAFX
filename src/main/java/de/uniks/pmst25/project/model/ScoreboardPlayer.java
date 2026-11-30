package de.uniks.pmst25.project.model;
import java.util.Objects;
import java.beans.PropertyChangeSupport;

public class ScoreboardPlayer
{
   public static final String PROPERTY_NAME = "name";
   public static final String PROPERTY_WINS = "wins";
   public static final String PROPERTY_LOSSES = "losses";
   private String name;
   private int wins;
   private int losses;
   protected PropertyChangeSupport listeners;

   public String getName()
   {
      return this.name;
   }

   public ScoreboardPlayer setName(String value)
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

   public int getWins()
   {
      return this.wins;
   }

   public ScoreboardPlayer setWins(int value)
   {
      if (value == this.wins)
      {
         return this;
      }

      final int oldValue = this.wins;
      this.wins = value;
      this.firePropertyChange(PROPERTY_WINS, oldValue, value);
      return this;
   }

   public int getLosses()
   {
      return this.losses;
   }

   public ScoreboardPlayer setLosses(int value)
   {
      if (value == this.losses)
      {
         return this;
      }

      final int oldValue = this.losses;
      this.losses = value;
      this.firePropertyChange(PROPERTY_LOSSES, oldValue, value);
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
      return result.substring(1);
   }
}
