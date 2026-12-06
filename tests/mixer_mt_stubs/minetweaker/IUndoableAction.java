package minetweaker;
public interface IUndoableAction {void apply();void undo();boolean canUndo();String describe();String describeUndo();Object getOverrideKey();}
