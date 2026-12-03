using UnityEngine;

namespace FracturedDestiny
{
    public sealed class PlayerProgression : MonoBehaviour
    {
        public int Level { get; private set; } = 1;
        public int Experience { get; private set; }
        public int ExperienceToNextLevel => 100 + (Level - 1) * 50;

        public void AddExperience(int amount)
        {
            if (amount <= 0)
                return;

            Experience += amount;
            while (Experience >= ExperienceToNextLevel)
            {
                Experience -= ExperienceToNextLevel;
                Level++;
            }
        }

        public void Restore(int level, int experience)
        {
            Level = Mathf.Max(1, level);
            Experience = Mathf.Max(0, experience);

            while (Experience >= ExperienceToNextLevel)
            {
                Experience -= ExperienceToNextLevel;
                Level++;
            }
        }
    }
}