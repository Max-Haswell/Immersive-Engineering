package blusunrize.immersiveengineering.common.blocks.multiblocks;

/** Two-phase formation helper. No world or Forge classes, so rollback can be tested independently. */
public final class MixerFormationTransaction
{
	public interface Operations
	{
		int size();
		/** Captures and validates all inputs before the first change. */
		boolean prepare();
		/** Replace one input; a failure may still have partially modified that position. */
		boolean replace(int index);
		/** Undo an attempted replacement, including an unsuccessful one. */
		void restore(int index);
		/** Called only after every replacement succeeds; must not mutate the world. */
		void finish();
	}
	private MixerFormationTransaction() {}
	public static boolean run(Operations ops)
	{
		if (ops == null || ops.size() < 0 || !ops.prepare()) return false;
		int attempted = 0;
		boolean complete = false;
		try
		{
			for (int i = 0; i < ops.size(); i++)
			{
				attempted = i+1;
				if (!ops.replace(i)) break;
				if (i == ops.size()-1) complete = true;
			}
			if (ops.size() == 0) complete = true;
			if (complete) ops.finish();
		}
		catch (RuntimeException error)
		{
			try { rollback(ops, attempted); }
			catch (RuntimeException rollbackError) { error.addSuppressed(rollbackError); }
			throw error;
		}
		if (!complete) rollback(ops, attempted);
		return complete;
	}
	private static void rollback(Operations ops, int attempted)
	{
		RuntimeException error = null;
		for (int i = attempted-1; i >= 0; i--)
			try { ops.restore(i); }
			catch (RuntimeException failure) { if (error == null) error = failure; else error.addSuppressed(failure); }
		if (error != null) throw error;
	}
}
